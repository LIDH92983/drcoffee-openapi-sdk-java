package client;

import exception.ApiException;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OpenApiClient {

  private final String clientId;
  private final String secretKey;
  private final String baseUrl;
  private final HttpClient httpClient;

  public OpenApiClient(String clientId, String secretKey, String baseUrl) {
    this.clientId = clientId;
    this.secretKey = secretKey;
    this.baseUrl = baseUrl;
    this.httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();
  }

  // ---------------- GET ----------------
  public String getRaw(String endpoint, Map<String, List<String>> queryParams, Map<String, String> headers) {
    return request("GET", endpoint, queryParams, null, headers);
  }

  // ---------------- POST ----------------
  public String postRaw(String endpoint, String body, Map<String, List<String>> queryParams, Map<String, String> headers) {
    return request("POST", endpoint, queryParams, body, headers);
  }

  // ---------------- Request Core ----------------
  private String request(String method, String endpoint, Map<String, List<String>> queryParams, String body, Map<String, String> headers) {
    try {
      String timestamp = String.valueOf(System.currentTimeMillis());
      String token = headers != null ? headers.getOrDefault("Authorization", "") : "";
      if (body == null) {
        body = "";  // 确保签名和发送请求时都不是 null
      }
      String signature = SignatureUtil.generateSignature(secretKey, method, endpoint, clientId, timestamp, body, queryParams, token);

      // 构造 URL
      String url = baseUrl + endpoint;
      if (queryParams != null && !queryParams.isEmpty()) {
        url += "?" + buildQueryString(queryParams);
      }

      HttpRequest.Builder builder = HttpRequest.newBuilder()
          .uri(URI.create(url))
          .timeout(Duration.ofSeconds(10));

      if ("POST".equalsIgnoreCase(method)) {
        builder.POST(HttpRequest.BodyPublishers.ofString(body != null ? body : ""));
      } else {
        builder.GET();
      }

      // 默认头
      builder.header("X-DRC-Client-ID", clientId);
      builder.header("X-DRC-Sign", signature);
      builder.header("X-DRC-Timestamp", timestamp);
      builder.header("Content-Type", "application/json");

      // 自定义头
      if (headers != null) {
        headers.forEach(builder::header);
      }

      HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() != 200) {
        throw new ApiException("API request failed: " + response.statusCode() + " - " + response.body());
      }

      return response.body();

    } catch (Exception e) {
      throw new ApiException("Request failed", e);
    }
  }

  // ---------------- 简单 query string 构造 ----------------
  private String buildQueryString(Map<String, List<String>> queryParams) throws UnsupportedEncodingException {
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<String, List<String>> entry : queryParams.entrySet()) {
      String key = URLEncoder.encode(entry.getKey(), "UTF-8");
      for (String value : entry.getValue()) {
        if (sb.length() > 0) sb.append("&");
        sb.append(key).append("=").append(URLEncoder.encode(value, "UTF-8"));
      }
    }
    return sb.toString();
  }

}
