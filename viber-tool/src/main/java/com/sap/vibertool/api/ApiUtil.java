package com.sap.vibertool.api;

import java.time.LocalDateTime;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class ApiUtil {

    static String VIBER_API_BASE_URL = "https://8.219.246.55/api";
    static String VIBER_APP_KEY = "viber_9bdd026388a8eb80e18da69d0760851d";
    static String VIBER_APP_SECRET = "U4GBcQXAySR6WUiLDmWglrTRgpDK-pneEvR4VT_9eRM";

    public static void main(String[] args) throws Exception {
        String body = "{\"taskId\":1234}";
        String r = request("/test", body);
        System.out.println("r:" + r);

        r = request("/task/detail", body);
        System.out.println("r:" + r);

    }

    public static String request(String path, String body) throws Exception {

        // 3. 生成时间戳和 Nonce
        String timestamp = String.valueOf(System.currentTimeMillis());
        // UUID 去掉横杠，对应 randomUUID().replaceAll('-', '')
        String nonce = UUID.randomUUID().toString().replace("-", "");

        // 4. 构建规范字符串 (Canonical String)
        // Node.js: ['POST', path, '', body, VIBER_APP_KEY, timestamp, nonce].join('\n')
        String canonical = String.join("\n", "POST", path, "", body, VIBER_APP_KEY,
                timestamp, nonce);
        System.out.println(canonical);
        // 5. 生成签名 (HMAC-SHA256 -> Base64)
        String signature = generateHmacSha256Base64(canonical, VIBER_APP_SECRET);

        // 6. 构建 URL
        // Node.js: new URL(path.slice(1), VIBER_API_BASE_URL.replace(/\/+$/, '') + '/')
        // 确保 baseURL 以 / 结尾，path 不以 / 开头
        String baseUrl = VIBER_API_BASE_URL.replaceAll("/+$", "") + "/";
        String fullPath = path.startsWith("/") ? path.substring(1) : path;
        URI uri = URI.create(baseUrl + fullPath);

        // 7. 创建 HTTP 客户端并发送请求
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .header("X-Api-Key", VIBER_APP_KEY)
                .header("X-Timestamp", timestamp)
                .header("X-Nonce", nonce)
                .header("X-Signature", signature)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // 8. 输出结果
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body: " + response.body());
        System.out.println(LocalDateTime.now().toString().substring(0, 19));

        return response.body();
    }

    /**
     * 生成 HMAC-SHA256 签名并转为 Base64 字符串
     *
     * @param data 待签名字符串
     * @param key  密钥
     * @return Base64 编码的签名字符串
     */
    private static String generateHmacSha256Base64(String data, String key) throws Exception {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256Hmac.init(secretKey);
        byte[] hashBytes = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashBytes);
    }

}
