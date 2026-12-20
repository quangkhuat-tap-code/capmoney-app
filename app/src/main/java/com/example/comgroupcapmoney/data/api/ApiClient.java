package com.example.comgroupcapmoney.data.api;

import android.content.Context;
import com.example.comgroupcapmoney.utils.SharedPrefManager;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class ApiClient {
    // Retrofit can 1 baseUrl co dinh; host va cong that duoc thay o interceptor theo ServerConfig,
    // nen doi dia chi may chu co hieu luc ngay, khong can tao lai Retrofit
    public static final String BASE_URL = ServerConfig.DEFAULT_ORIGIN + "/api/";

    // Goc de ghep duong dan anh (/uploads/...) tu server
    public static String getImageBaseUrl() {
        return ServerConfig.getOrigin();
    }

    private static Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            ServerConfig.init(context);
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request.Builder builder = original.newBuilder();

                        HttpUrl target = HttpUrl.parse(ServerConfig.getOrigin());
                        if (target != null) {
                            builder.url(original.url().newBuilder()
                                    .scheme(target.scheme())
                                    .host(target.host())
                                    .port(target.port())
                                    .build());
                        }

                        String token = SharedPrefManager.getInstance(context).getToken();
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(builder.build());
                    })
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}