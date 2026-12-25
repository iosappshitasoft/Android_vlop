package com.app.helper;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import com.app.model.GetSet;
import com.app.utils.Constants;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

/**
 * DM WebSocket (web team): {@code wss://dev.alhawanajd.com/ws/{userId}}
 * Frame format: {@code { "event": "...", "data": { } }}
 * <p>
 * Separate from {@link AppWebSocket}. Logcat filter: {@code DM_SOCKET}
 */
public class DmWebSocketHelper {

    public static final String SOCKET_NAME = "DM_SOCKET";

    private static final long CONNECT_TIMEOUT_MS = 12_000L;
    private static final long RECONNECT_DELAY_MS = 2_000L;
    private static final int MAX_PENDING = 40;

    private static DmWebSocketHelper instance;

    private WebSocketClient client;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private final AtomicBoolean manualDisconnect = new AtomicBoolean(false);
    private final List<String> pendingPayloads = new ArrayList<>();
    private Runnable connectTimeoutRunnable;
    private Runnable reconnectRunnable;
    private int reconnectAttempt = 0;

    public interface Listener {
        void onDmConnected();

        void onDmEvent(String event, JSONObject data);

        void onDmClosed();

        void onDmError(String description);
    }

    /**
     * Prints only socket event name + data.
     * Example: {@code message.send | data={"conversation_id":"...","text":"Hi"}}
     * Logcat filter tag: {@link #SOCKET_NAME} ({@code DM_SOCKET})
     */
    public static void printSocket(String event, Object data) {
        String name = event != null ? event : "";
        String dataStr = data == null ? "{}" : String.valueOf(data);
        Log.e(SOCKET_NAME, name + " | data=" + dataStr);
    }

    /** Back-compat: ignore direction, print event + data only. */
    public static void printSocket(String direction, String event, Object data) {
        printSocket(event, data);
    }

    public static void printSocketInfo(String message) {
        Log.e(SOCKET_NAME, message != null ? message : "");
    }

    public static synchronized DmWebSocketHelper getInstance() {
        if (instance == null) {
            instance = new DmWebSocketHelper();
        }
        return instance;
    }

    /** Register a listener (ChatActivity + Inbox can both listen). */
    public void setListener(Listener listener) {
        addListener(listener);
    }

    public void addListener(Listener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void clearListener(Listener listener) {
        removeListener(listener);
    }

    public void removeListener(Listener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }


    public boolean isOpen() {
        try {
            return client != null && client.isOpen();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Web team URL: {@code wss://dev.alhawanajd.com/ws/{userId}}
     * Same path style as legacy chat socket (own user id in path).
     */
    private URI buildSocketUri(String userId) throws Exception {
        String base = Constants.DM_SOCKET_URL;
        if (TextUtils.isEmpty(base)) {
            throw new IllegalStateException("DM_SOCKET_URL empty");
        }
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        // Exact form: wss://dev.alhawanajd.com/ws/{userId}
        return new URI(base + userId);
    }

    public synchronized void connect() {
        manualDisconnect.set(false);
        String userId = GetSet.getUserId();
        if (TextUtils.isEmpty(userId)) {
            printSocketInfo("CONNECT skipped | data={missing userId}");
            return;
        }
        if (isOpen()) {
            printSocketInfo("CONNECT skipped | data={already open}");
            flushPending();
            return;
        }
        if (!connecting.compareAndSet(false, true)) {
            printSocketInfo("CONNECT skipped | data={already connecting}");
            return;
        }

        // Drop any half-open previous client so we never stay stuck.
        closeClientQuietly();

        try {
            final URI serverUri = buildSocketUri(userId);
            printSocket("CONNECTING", "connect",
                    "{\"url\":\"" + serverUri + "\",\"user_id\":\"" + userId + "\"}");

            client = new WebSocketClient(serverUri, new Draft_6455()) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    // Ignore callbacks from a replaced/closed client
                    if (DmWebSocketHelper.this.client != this) {
                        return;
                    }
                    connecting.set(false);
                    reconnectAttempt = 0;
                    cancelConnectTimeout();
                    printSocket("CONNECTED", "open",
                            "{\"http_status\":"
                                    + (handshakedata != null ? handshakedata.getHttpStatus() : -1)
                                    + "}");
                    mainHandler.post(() -> {
                        flushPending();
                        for (Listener l : listeners) {
                            try { l.onDmConnected(); } catch (Exception ignored) {}
                        }
                    });
                }

                @Override
                public void onMessage(String message) {
                    if (DmWebSocketHelper.this.client != this) {
                        return;
                    }
                    mainHandler.post(() -> dispatchMessage(message));
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    // Stale close after forceReconnect/closeClientQuietly must not clear connecting
                    // or schedule a second connect — that leaves the DM socket stuck after resume.
                    if (DmWebSocketHelper.this.client != this) {
                        printSocket("CLOSED", "close",
                                "{\"code\":" + code
                                        + ",\"reason\":" + JSONObject.quote(reason != null ? reason : "")
                                        + ",\"remote\":" + remote
                                        + ",\"stale\":true}");
                        return;
                    }
                    connecting.set(false);
                    cancelConnectTimeout();
                    printSocket("CLOSED", "close",
                            "{\"code\":" + code
                                    + ",\"reason\":" + JSONObject.quote(reason != null ? reason : "")
                                    + ",\"remote\":" + remote + "}");
                    mainHandler.post(() -> {
                        for (Listener l : listeners) {
                            try { l.onDmClosed(); } catch (Exception ignored) {}
                        }
                        scheduleReconnect();
                    });
                }

                @Override
                public void onError(Exception ex) {
                    if (DmWebSocketHelper.this.client != this) {
                        return;
                    }
                    connecting.set(false);
                    cancelConnectTimeout();
                    String msg = ex != null ? ex.getMessage() : "unknown";
                    printSocket("ERROR", "error",
                            "{\"message\":" + JSONObject.quote(msg != null ? msg : "unknown") + "}");
                    mainHandler.post(() -> {
                        for (Listener l : listeners) {
                            try { l.onDmError(msg); } catch (Exception ignored) {}
                        }
                        // onClose usually follows; still schedule in case it doesn't
                        scheduleReconnect();
                    });
                }
            };

            if ("wss".equalsIgnoreCase(serverUri.getScheme())) {
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, null, null);
                SSLSocketFactory factory = sslContext.getSocketFactory();
                client.setSocketFactory(factory);
            }

            client.setConnectionLostTimeout(20);
            startConnectTimeout();
            // Non-blocking connect on a worker thread (library requirement for some devices).
            new Thread(() -> {
                try {
                    client.connect();
                } catch (Exception e) {
                    connecting.set(false);
                    cancelConnectTimeout();
                    printSocket("ERROR", "connect_thread",
                            "{\"message\":\"" + (e.getMessage() != null ? e.getMessage() : "unknown") + "\"}");
                    mainHandler.post(this::scheduleReconnect);
                }
            }, "dm-ws-connect").start();
        } catch (Exception e) {
            connecting.set(false);
            cancelConnectTimeout();
            printSocket("ERROR", "connect",
                    "{\"message\":\"" + (e.getMessage() != null ? e.getMessage() : "unknown") + "\"}");
            String err = e.getMessage();
            for (Listener l : listeners) {
                try { l.onDmError(err); } catch (Exception ignored) {}
            }
            scheduleReconnect();
        }
    }

    /** Force a fresh connection (clears stuck connecting state). */
    public synchronized void forceReconnect() {
        printSocketInfo("FORCE_RECONNECT");
        cancelReconnect();
        connecting.set(false);
        closeClientQuietly();
        connect();
    }

    private void startConnectTimeout() {
        cancelConnectTimeout();
        connectTimeoutRunnable = () -> {
            if (!isOpen() && connecting.get()) {
                printSocketInfo("CONNECT_TIMEOUT — resetting stuck connection");
                connecting.set(false);
                closeClientQuietly();
                scheduleReconnect();
            }
        };
        mainHandler.postDelayed(connectTimeoutRunnable, CONNECT_TIMEOUT_MS);
    }

    private void cancelConnectTimeout() {
        if (connectTimeoutRunnable != null) {
            mainHandler.removeCallbacks(connectTimeoutRunnable);
            connectTimeoutRunnable = null;
        }
    }

    private void scheduleReconnect() {
        if (manualDisconnect.get()) {
            return;
        }
        if (isOpen() || connecting.get()) {
            return;
        }
        cancelReconnect();
        long delay = Math.min(RECONNECT_DELAY_MS * (1L << Math.min(reconnectAttempt, 4)), 30_000L);
        reconnectAttempt++;
        printSocketInfo("RECONNECT scheduled in " + delay + "ms (attempt=" + reconnectAttempt + ")");
        reconnectRunnable = () -> {
            if (!manualDisconnect.get() && !isOpen()) {
                connecting.set(false);
                connect();
            }
        };
        mainHandler.postDelayed(reconnectRunnable, delay);
    }

    private void cancelReconnect() {
        if (reconnectRunnable != null) {
            mainHandler.removeCallbacks(reconnectRunnable);
            reconnectRunnable = null;
        }
    }

    private void closeClientQuietly() {
        try {
            if (client != null) {
                try {
                    client.close();
                } catch (Exception ignored) {
                }
            }
        } finally {
            client = null;
        }
    }

    private void dispatchMessage(String message) {
        if (TextUtils.isEmpty(message)) {
            return;
        }
        try {
            JSONObject root = new JSONObject(message);
            String event = root.optString("event", "");
            JSONObject data = root.optJSONObject("data");
            if (data == null) {
                data = new JSONObject();
            }
            // Always log inbound frames (presence listen must show in Logcat: DM_SOCKET)
            if (Constants.DM_EVENT_PRESENCE.equals(event)) {
                printSocket("presence (listen)", data);
            } else {
                printSocket(event, data);
            }
            if (listeners.isEmpty()) {
                printSocketInfo("no listener attached");
            } else {
                final JSONObject payload = data;
                for (Listener l : listeners) {
                    try { l.onDmEvent(event, payload); } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            printSocket("parse_error",
                    "{\"raw\":" + JSONObject.quote(message)
                            + ",\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "")
                            + "}");
        }
    }

    private void enqueuePayload(String payload) {
        synchronized (pendingPayloads) {
            if (pendingPayloads.size() >= MAX_PENDING) {
                pendingPayloads.remove(0);
            }
            pendingPayloads.add(payload);
            printSocketInfo("QUEUED pending=" + pendingPayloads.size());
        }
    }

    private void flushPending() {
        List<String> copy;
        synchronized (pendingPayloads) {
            if (pendingPayloads.isEmpty()) return;
            copy = new ArrayList<>(pendingPayloads);
            pendingPayloads.clear();
        }
        for (String payload : copy) {
            try {
                if (isOpen()) {
                    printSocket("flush", payload);
                    client.send(payload);
                } else {
                    enqueuePayload(payload);
                    break;
                }
            } catch (Exception e) {
                printSocket("SEND_ERROR", "flush",
                        "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
            }
        }
    }

    public void sendEvent(String event, JSONObject data) {
        try {
            JSONObject safeData = data != null ? data : new JSONObject();
            JSONObject root = new JSONObject();
            root.put("event", event);
            root.put("data", safeData);
            String payload = root.toString();
            if (isOpen()) {
                printSocket(event, safeData);
                client.send(payload);
            } else {
                printSocket(event, safeData);
                printSocketInfo("queued — socket not open");
                enqueuePayload(payload);
                if (!connecting.get()) {
                    connect();
                }
            }
        } catch (Exception e) {
            printSocket(event,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    public boolean sendTextMessage(String conversationId, String receiverId, String text) {
        try {
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            data.put("receiver_id", receiverId);
            data.put("type", "text");
            data.put("text", text);
            return sendMessageData(data);
        } catch (Exception e) {
            printSocket(Constants.DM_EVENT_MESSAGE_SEND,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
            return false;
        }
    }

    /** Guide media send: type image|video + media_url + optional media_meta. */
    public boolean sendMediaMessage(String conversationId,
                                    String receiverId,
                                    String type,
                                    String mediaUrl,
                                    JSONObject mediaMeta) {
        try {
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            data.put("receiver_id", receiverId);
            data.put("type", type);
            data.put("text", "");
            data.put("media_url", mediaUrl);
            if (mediaMeta != null) {
                data.put("media_meta", mediaMeta);
            }
            return sendMessageData(data);
        } catch (Exception e) {
            printSocket(Constants.DM_EVENT_MESSAGE_SEND,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
            return false;
        }
    }

    private boolean sendMessageData(JSONObject data) throws Exception {
        if (!isOpen()) {
            printSocket(Constants.DM_EVENT_MESSAGE_SEND, data);
            printSocketInfo("queued — socket not open");
            JSONObject root = new JSONObject();
            root.put("event", Constants.DM_EVENT_MESSAGE_SEND);
            root.put("data", data);
            enqueuePayload(root.toString());
            if (!connecting.get()) {
                connect();
            }
            return false;
        }
        sendEvent(Constants.DM_EVENT_MESSAGE_SEND, data);
        return true;
    }

    public void sendDelivered(String conversationId, String messageId) {
        try {
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            data.put("message_id", messageId);
            sendEvent(Constants.DM_EVENT_MESSAGE_DELIVERED, data);
        } catch (Exception e) {
            printSocket(Constants.DM_EVENT_MESSAGE_DELIVERED,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    public void sendRead(String conversationId, String upToMessageId) {
        try {
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            data.put("up_to_message_id", upToMessageId);
            sendEvent(Constants.DM_EVENT_MESSAGE_READ, data);
        } catch (Exception e) {
            printSocket(Constants.DM_EVENT_MESSAGE_READ,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    /** Guide: share media/text to multiple receivers — event {@code share.send}. */
    public void sendShare(org.json.JSONArray receiverIds,
                          String type,
                          String mediaUrl,
                          JSONObject mediaMeta,
                          String text) {
        try {
            JSONObject data = new JSONObject();
            data.put("receiver_ids", receiverIds != null ? receiverIds : new org.json.JSONArray());
            data.put("type", type != null ? type : "image");
            data.put("media_url", mediaUrl != null ? mediaUrl : "");
            if (mediaMeta != null) {
                data.put("media_meta", mediaMeta);
            }
            data.put("text", text != null ? text : "");
            sendEvent(Constants.DM_EVENT_SHARE_SEND, data);
        } catch (Exception e) {
            printSocket(Constants.DM_EVENT_SHARE_SEND,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    public void sendTyping(String conversationId, String receiverId, boolean start) {
        try {
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            data.put("receiver_id", receiverId);
            String event = start ? Constants.DM_EVENT_TYPING_START : Constants.DM_EVENT_TYPING_STOP;
            // Don't queue endless typing while offline — only send if open / connecting attempt.
            if (!isOpen()) {
                if (!connecting.get()) {
                    connect();
                }
                return;
            }
            sendEvent(event, data);
        } catch (Exception e) {
            printSocket(start ? Constants.DM_EVENT_TYPING_START : Constants.DM_EVENT_TYPING_STOP,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    /**
     * After app returns to foreground: clear any stuck connect state and open a fresh socket.
     * Server then emits Socket 7 presence (online=true). Safe no-op when already open.
     */
    public synchronized void ensureConnectedAfterForeground() {
        if (isOpen()) {
            flushPending();
            return;
        }
        forceReconnect();
    }

    /** Guide: open this conversation chat screen — {@code inbox.open}. */
    public void sendInboxOpen(String conversationId) {
        sendInboxPresence(Constants.DM_EVENT_INBOX_OPEN, conversationId);
    }

    /** Guide: leave this conversation chat screen — {@code inbox.close}. */
    public void sendInboxClose(String conversationId) {
        sendInboxPresence(Constants.DM_EVENT_INBOX_CLOSE, conversationId);
    }

    private void sendInboxPresence(String event, String conversationId) {
        try {
            if (TextUtils.isEmpty(conversationId)) {
                printSocket(event, "{\"error\":\"missing conversation_id\"}");
                return;
            }
            JSONObject data = new JSONObject();
            data.put("conversation_id", conversationId);
            sendEvent(event, data);
        } catch (Exception e) {
            printSocket(event,
                    "{\"error\":" + JSONObject.quote(e.getMessage() != null ? e.getMessage() : "") + "}");
        }
    }

    public synchronized void disconnect() {
        manualDisconnect.set(true);
        cancelReconnect();
        cancelConnectTimeout();
        connecting.set(false);
        printSocket("DISCONNECT",
                "{\"user_id\":" + JSONObject.quote(GetSet.getUserId() != null ? GetSet.getUserId() : "") + "}");
        closeClientQuietly();
    }
}
