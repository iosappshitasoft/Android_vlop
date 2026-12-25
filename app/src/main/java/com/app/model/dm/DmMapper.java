package com.app.model.dm;

import android.text.TextUtils;

import com.app.model.ChatResponse;
import com.app.utils.Constants;

/**
 * Maps DM API / socket payloads into existing {@link ChatResponse} used by inbox & chat UI.
 */
public final class DmMapper {

    private DmMapper() {
    }

    public static ChatResponse toInboxItem(DmConversationItem item) {
        ChatResponse chat = new ChatResponse();
        if (item == null) {
            return chat;
        }
        chat.setChatId(item.getConversationId());
        chat.setUserId(item.getReceiverId());
        chat.setReceiverId(item.getReceiverId());
        chat.setUserName(item.getReceiverName());
        chat.setUserImage(item.getReceiverImage());
        chat.setUnreadCount(item.getUnreadCount());
        chat.setOnlineStatus(item.isOnline());
        chat.setMuted(item.isMuted());
        chat.setPinned(item.isPinned());
        chat.setBlocked(item.isBlocked());
        chat.setReported(item.isReported());
        chat.setChatType(Constants.TAG_USER_CHAT);
        chat.setChatTime(item.getLastMessageAt());

        DmMessage last = item.getLastMessage();
        if (last != null) {
            chat.setMessageType(normalizeType(last.getType()));
            chat.setMessage(previewText(last));
            chat.setSender_id(last.getSenderId());
            chat.setMessageId(last.getMessageId());
            if (TextUtils.isEmpty(chat.getChatTime()) && !TextUtils.isEmpty(last.getCreatedAt())) {
                chat.setChatTime(last.getCreatedAt());
            }
        } else {
            chat.setMessageType(Constants.TAG_TEXT);
            chat.setMessage("");
        }
        return chat;
    }

    public static ChatResponse toChatMessage(DmMessage message, String partnerImage, String partnerName) {
        ChatResponse chat = new ChatResponse();
        if (message == null) {
            return chat;
        }
        chat.setMessageId(message.getMessageId());
        chat.setChatId(message.getConversationId());
        chat.setSender_id(message.getSenderId());
        chat.setUserId(message.getSenderId());
        chat.setReceiverId(message.getReceiverId());
        chat.setMessageType(normalizeType(message.getType()));
        boolean sentByMe = message.getIsSender() != null
                ? message.isSender()
                : TextUtils.equals(message.getSenderId(), com.app.model.GetSet.getUserId());
        chat.setMessageEnd(sentByMe ? Constants.TAG_SEND : Constants.TAG_RECEIVED);
        chat.setMessage(bodyForMessage(message));
        chat.setDeliveryStatus(mapDeliveryStatus(message.getStatus()));
        chat.setProgress(Constants.TAG_COMPLETED);
        chat.setChatTime(message.getCreatedAt());
        chat.setCreatedAt(message.getCreatedAt());
        chat.setChatType(Constants.TAG_USER_CHAT);
        chat.setUserImage(partnerImage);
        chat.setUserName(partnerName);
        // Image/gif/sticker: media_url is displayable. Video media_url is usually .mp4 — do NOT
        // set it as thumbnail (causes recycled ImageView to flash wrong bitmaps while Glide
        // decodes a video frame). UI keeps local thumb or shows a placeholder instead.
        if (Constants.TAG_IMAGE.equals(chat.getMessageType())
                || Constants.TAG_GIF.equals(chat.getMessageType())
                || "sticker".equals(chat.getMessageType())) {
            chat.setThumbnail(message.getMediaUrl());
        }
        return chat;
    }

    public static ChatResponse createOptimisticText(String clientMessageId,
                                                    String conversationId,
                                                    String partnerId,
                                                    String text,
                                                    String partnerImage,
                                                    String partnerName) {
        ChatResponse chat = new ChatResponse();
        chat.setMessageId(clientMessageId);
        chat.setChatId(conversationId);
        chat.setSender_id(com.app.model.GetSet.getUserId());
        chat.setUserId(com.app.model.GetSet.getUserId());
        chat.setReceiverId(partnerId);
        chat.setMessageType(Constants.TAG_TEXT);
        chat.setMessageEnd(Constants.TAG_SEND);
        chat.setMessage(text);
        chat.setDeliveryStatus(Constants.TAG_SENDING);
        chat.setProgress(Constants.TAG_SENDING);
        chat.setChatTime(com.app.utils.AppUtils.getCurrentUTCTime(com.app.alhawanajd.App.getInstance()));
        chat.setChatType(Constants.TAG_USER_CHAT);
        chat.setUserImage(partnerImage);
        chat.setUserName(partnerName);
        return chat;
    }

    public static ChatResponse createOptimisticMedia(String clientMessageId,
                                                     String conversationId,
                                                     String partnerId,
                                                     String mediaType,
                                                     String localOrRemoteUrl,
                                                     String thumbUrl,
                                                     String partnerImage,
                                                     String partnerName) {
        ChatResponse chat = new ChatResponse();
        chat.setMessageId(clientMessageId);
        chat.setChatId(conversationId);
        chat.setSender_id(com.app.model.GetSet.getUserId());
        chat.setUserId(com.app.model.GetSet.getUserId());
        chat.setReceiverId(partnerId);
        chat.setMessageType(normalizeType(mediaType));
        chat.setMessageEnd(Constants.TAG_SEND);
        chat.setMessage(localOrRemoteUrl);
        chat.setThumbnail(thumbUrl);
        chat.setDeliveryStatus(Constants.TAG_SENDING);
        chat.setProgress(Constants.TAG_SENDING);
        chat.setChatTime(com.app.utils.AppUtils.getCurrentUTCTime(com.app.alhawanajd.App.getInstance()));
        chat.setChatType(Constants.TAG_USER_CHAT);
        chat.setUserImage(partnerImage);
        chat.setUserName(partnerName);
        return chat;
    }

    public static String normalizeType(String type) {
        if (type == null) {
            return Constants.TAG_TEXT;
        }
        switch (type.toLowerCase()) {
            case "image":
                return Constants.TAG_IMAGE;
            case "audio":
                return Constants.TAG_AUDIO;
            case "video":
                return Constants.TAG_VIDEO;
            case "gif":
                return Constants.TAG_GIF;
            case "sticker":
                return "sticker";
            case "text":
            default:
                return Constants.TAG_TEXT;
        }
    }

    private static String previewText(DmMessage last) {
        String type = normalizeType(last.getType());
        // Media types: inbox shows localized label (Image / GIF / Video…), not URL/empty text
        if (Constants.TAG_IMAGE.equals(type)
                || Constants.TAG_AUDIO.equals(type)
                || Constants.TAG_VIDEO.equals(type)
                || Constants.TAG_GIF.equals(type)
                || "sticker".equals(type)) {
            return "";
        }
        return last.getText() != null ? last.getText() : "";
    }

    private static String bodyForMessage(DmMessage message) {
        String type = normalizeType(message.getType());
        if (Constants.TAG_IMAGE.equals(type)
                || Constants.TAG_VIDEO.equals(type)
                || Constants.TAG_GIF.equals(type)
                || "sticker".equals(type)
                || Constants.TAG_AUDIO.equals(type)) {
            return !TextUtils.isEmpty(message.getMediaUrl()) ? message.getMediaUrl() : "";
        }
        return message.getText() != null ? message.getText() : "";
    }

    public static String mapDeliveryStatus(String status) {
        if (status == null) {
            return Constants.TAG_SEND;
        }
        switch (status.toLowerCase()) {
            case "sending":
                return Constants.TAG_SENDING;
            case "failed":
                return "failed";
            case "read":
                return Constants.TAG_READ;
            case "delivered":
            case "sent":
            default:
                return Constants.TAG_SEND;
        }
    }
}
