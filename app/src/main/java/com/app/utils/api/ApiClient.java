package com.app.utils.api;

import android.content.Context;
import android.util.Log;

import com.app.alhawanajd.App;
import com.app.helper.LocaleManager;
import com.app.model.GetSet;
import com.app.utils.Constants;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.ConnectionSpec;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import timber.log.Timber;

/**
 * Created by hitasoft on 12/3/18.
 */

public class ApiClient {

    private static final String TAG = ApiClient.class.getSimpleName();
    private static Retrofit retrofit = null;
    private static Retrofit uploadRetrofit = null;
    private static Retrofit giphyRetrofit = null;
    private static Retrofit smsOtpRetrofit = null;
    private static final int HTTP_TIMEOUT_MS = 30000;
    private static final int HTTP_READ_TIMEOUT = 30000;
    private static final int HTML_ERROR_RETRY_COUNT = 2;
    private static final MediaType JSON_MEDIA_TYPE =
            MediaType.parse("application/json; charset=utf-8");
    private static final String JSON_ERROR_BODY =
            "{\"status\":\"false\",\"message\":\"invalid_response\"}";

    public static Retrofit getClient() {

        if (retrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor(/*new HttpLoggingInterceptor.Logger() {
                @Override
                public void log(@NonNull String s) {
                    try {
                        JSONObject jsonObject = new JSONObject(s);
                        Timber.tag(TAG).d("%s", App.getGsonPrettyInstance().toJson(jsonObject));
                    } catch (JSONException e) {
                        Timber.tag(TAG).d("%s", s);
                    }
                }
            }*/);
            logging.level(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(HTTP_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                    .readTimeout(HTTP_READ_TIMEOUT, TimeUnit.MILLISECONDS)
                    .addInterceptor(headerInterceptor(true))
                    .addInterceptor(htmlErrorRetryInterceptor())
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.API_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /** Separate client for api.giphy.com (no app auth headers). */
    public static Retrofit getGiphyClient() {
        if (giphyRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.level(HttpLoggingInterceptor.Level.BASIC);
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(HTTP_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                    .readTimeout(HTTP_READ_TIMEOUT, TimeUnit.MILLISECONDS)
                    .addInterceptor(logging)
                    .build();
            giphyRetrofit = new Retrofit.Builder()
                    .baseUrl(Constants.GIPHY_API_BASE)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return giphyRetrofit;
    }

    /** Separate client for sms.alhawanajd.com OTP APIs only (same headers as main APIs). */
    public static Retrofit getSmsOtpClient() {
        if (smsOtpRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.level(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(HTTP_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                    .readTimeout(HTTP_READ_TIMEOUT, TimeUnit.MILLISECONDS)
                    .addInterceptor(headerInterceptor(true))
                    .addInterceptor(htmlErrorRetryInterceptor())
                    .addInterceptor(logging)
                    .build();
            smsOtpRetrofit = new Retrofit.Builder()
                    .baseUrl(Constants.SMS_OTP_BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return smsOtpRetrofit;
    }

    public static Retrofit getUploadClient() {

        if (uploadRetrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.level(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(2, TimeUnit.MINUTES)
                    .readTimeout(2, TimeUnit.MINUTES)
                    .addInterceptor(headerInterceptor(false))
                    .addInterceptor(logging)
                    .build();

            uploadRetrofit = new Retrofit.Builder()
                    .baseUrl(Constants.API_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return uploadRetrofit;
    }

    private static Interceptor headerInterceptor(boolean closeConnection) {
        return new Interceptor() {
            @Override
            public Response intercept(@NotNull Chain chain) throws IOException {
                Request original = chain.request();
                String language = getAcceptLanguage();
                Request.Builder requestBuilder = original.newBuilder()
                        .addHeader(Constants.TAG_AUTHORIZATION,
                                GetSet.getAuthToken() != null ? GetSet.getAuthToken() : "")
                        .addHeader(Constants.TAG_USER_ID, GetSet.getUserId() != null ? GetSet.getUserId() : "")
                        .addHeader(Constants.TAG_ACCEPT_LANGUAGE, language)
                        .header("Accept", "application/json");
                if (closeConnection) {
                    requestBuilder.addHeader("Connection", "close");
                }
                Timber.tag(TAG).i("getClient: %s", "-" + GetSet.getAuthToken());
                Log.d(TAG, "intercept_userId: " + GetSet.getUserId());
                Log.d(TAG, "intercept_language: " + language);
                return chain.proceed(requestBuilder.build());
            }
        };
    }

    private static String getAcceptLanguage() {
        try {
            Context context = App.getInstance();
            if (context != null) {
                String code = LocaleManager.getLanguageCode(context);
                if (code != null && code.toLowerCase().startsWith("ar")) {
                    return "ar";
                }
                if (code != null && !code.trim().isEmpty()) {
                    return "en";
                }
            }
        } catch (Exception ignored) {
        }
        return LocaleManager.isRTL() ? "ar" : "en";
    }

    private static Interceptor htmlErrorRetryInterceptor() {
        return new Interceptor() {
            @Override
            public Response intercept(@NotNull Chain chain) throws IOException {
                Request request = chain.request();
                Response response = chain.proceed(request);
                RequestBody body = request.body();
                boolean canRetry = body == null || !body.isOneShot();
                int retry = 0;
                while (canRetry && isHtmlError(response) && retry < HTML_ERROR_RETRY_COUNT) {
                    response.close();
                    retry++;
                    Log.w(TAG, "Retrying HTML/404 response " + retry + " " + request.url());
                    response = chain.proceed(request);
                }
                if (isHtmlError(response)) {
                    return toJsonErrorResponse(request, response);
                }
                return response;
            }
        };
    }

    private static boolean isHtmlError(Response response) {
        if (response == null) return false;
        String contentType = response.header("Content-Type", "");
        if (contentType == null) contentType = "";
        return contentType.toLowerCase().contains("text/html");
    }

    private static Response toJsonErrorResponse(Request request, Response htmlResponse) {
        int code = htmlResponse.code();
        Protocol protocol = htmlResponse.protocol();
        htmlResponse.close();
        if (code >= 200 && code < 300) {
            code = 502;
        }
        return new Response.Builder()
                .request(request)
                .protocol(protocol)
                .code(code)
                .message("Invalid JSON response")
                .body(ResponseBody.create(JSON_MEDIA_TYPE, JSON_ERROR_BODY))
                .header("Content-Type", "application/json; charset=utf-8")
                .build();
    }

}