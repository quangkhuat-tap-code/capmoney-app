package com.example.comgroupcapmoney.data.api;

import java.util.Locale;
import okhttp3.HttpUrl;

// Chuan hoa dia chi may chu nguoi dung go (vd "192.168.1.5", "192.168.1.5:5000",
// "http://192.168.1.5:5000/api/") ve dang "http://host:cong". Thuan Java de unit test.
public final class ServerAddress {

    public static final int DEFAULT_PORT = 5000;

    private ServerAddress() {}

    // Tra ve "scheme://host:port", null neu dia chi khong hop le
    public static String normalize(String input) {
        if (input == null) return null;
        String s = input.trim();
        if (s.isEmpty() || s.contains(" ")) return null;

        String lower = s.toLowerCase(Locale.ROOT);
        String withScheme;
        String rest;
        if (lower.startsWith("http://")) {
            withScheme = s;
            rest = s.substring("http://".length());
        } else if (lower.startsWith("https://")) {
            withScheme = s;
            rest = s.substring("https://".length());
        } else if (lower.contains("://")) {
            return null; // ftp://, ws://... khong ho tro
        } else {
            withScheme = "http://" + s;
            rest = s;
        }

        int slash = rest.indexOf('/');
        String authority = slash >= 0 ? rest.substring(0, slash) : rest;
        if (authority.isEmpty()) return null;
        boolean hasPort = authority.contains(":");

        HttpUrl url = HttpUrl.parse(withScheme);
        if (url == null || url.host().isEmpty()) return null;
        // Chi nhan IP hoac ten may chu co dau cham hoac "localhost"; chan chuoi vo nghia nhu "abc"
        String host = url.host();
        if (!host.contains(".") && !host.equals("localhost")) return null;

        int port = hasPort ? url.port() : DEFAULT_PORT;
        return url.scheme() + "://" + host + ":" + port;
    }

    // "http://192.168.1.5:5000" -> "192.168.1.5:5000" de hien tren giao dien
    public static String display(String origin) {
        if (origin == null) return "";
        if (origin.startsWith("http://")) return origin.substring("http://".length());
        return origin;
    }
}
