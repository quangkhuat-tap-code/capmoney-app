package com.example.comgroupcapmoney.data.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

// Dia chi may chu backend do nguoi dung chon. Luu file rieng de dang xuat
// (SharedPrefManager.clear) khong xoa mat dia chi.
public final class ServerConfig {

    // 10.0.2.2 la IP tro ve localhost cua may tinh khi chay tren may ao Android
    public static final String DEFAULT_ORIGIN = "http://10.0.2.2:5000";

    private static final String PREFS = "CapMoneyServer";
    private static final String KEY_ORIGIN = "server_origin";

    private static volatile String origin;

    public interface ReachableCallback {
        void onResult(boolean reachable);
    }

    private ServerConfig() {}

    public static void init(Context context) {
        if (origin != null) return;
        String saved = prefs(context).getString(KEY_ORIGIN, null);
        String normalized = ServerAddress.normalize(saved);
        origin = normalized != null ? normalized : DEFAULT_ORIGIN;
    }

    public static String getOrigin() {
        String o = origin;
        return o != null ? o : DEFAULT_ORIGIN;
    }

    public static boolean isDefault() {
        return DEFAULT_ORIGIN.equals(getOrigin());
    }

    // newOrigin phai da qua ServerAddress.normalize
    public static void save(Context context, String newOrigin) {
        origin = newOrigin;
        prefs(context).edit().putString(KEY_ORIGIN, newOrigin).apply();
    }

    // Goi thu 1 API; nhan duoc bat ky ma HTTP nao (ke ca 401) la may chu dang chay o dia chi do
    public static void checkReachable(String testOrigin, ReachableCallback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(4, TimeUnit.SECONDS)
                .build();
        Request request = new Request.Builder().url(testOrigin + "/api/categories").get().build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                main.post(() -> callback.onResult(false));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                response.close();
                main.post(() -> callback.onResult(true));
            }
        });
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
