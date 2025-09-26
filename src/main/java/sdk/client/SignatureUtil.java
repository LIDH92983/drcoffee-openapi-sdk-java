package sdk.client;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

import java.util.Base64;

public class SignatureUtil {

  private static final String TOKEN_HEADER = "Authorization";

  public static String generateSignature(String secret,
      String method,
      String uri,
      String clientId,
      String timestamp,
      String body,
      Map<String, List<String>> queryParams,
      String token) throws Exception {
    String bodyMD5 = md5Hash(body);
    String canonicalHeaders = buildCanonicalHeaders(Map.of(
        "X-DRC-Client-ID", clientId,
        "X-DRC-Timestamp", timestamp
    ), token);

    String canonicalQuery = buildCanonicalQueryString(queryParams);

    String canonicalString = String.format("%s\n%s\n%s\n%s\n%s",
        method, uri, canonicalQuery, canonicalHeaders, bodyMD5);

    byte[] hmacSha1 = hmacSha1(secret, canonicalString);
    return Base64.getEncoder().encodeToString(hmacSha1);
  }

  public static String buildCanonicalQueryString(Map<String, List<String>> queryParams) {
    if (queryParams == null || queryParams.isEmpty()) return "";

    List<String> keys = new ArrayList<>(queryParams.keySet());
    Collections.sort(keys);

    List<String> parts = new ArrayList<>();
    for (String key : keys) {
      List<String> values = queryParams.get(key);
      Collections.sort(values);
      for (String value : values) {
        parts.add(URLEncoder.encode(key, StandardCharsets.UTF_8) + "=" +
            URLEncoder.encode(value, StandardCharsets.UTF_8));
      }
    }
    return String.join("&", parts);
  }

  public static String buildCanonicalHeaders(Map<String, String> headers, String token) {
    List<String> keys = new ArrayList<>(headers.keySet());
    Collections.sort(keys);

    List<String> parts = new ArrayList<>();
    for (String key : keys) {
      parts.add(key + ":" + headers.get(key));
    }
    if (token != null && !token.isEmpty()) {
      parts.add(TOKEN_HEADER + ":" + token);
    }
    return String.join("\n", parts);
  }

  private static String md5Hash(String data) throws Exception {
    MessageDigest md = MessageDigest.getInstance("MD5");
    byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
    StringBuilder sb = new StringBuilder();
    for (byte b : digest) {
      sb.append(String.format("%02X", b));
    }
    return sb.toString();
  }

  private static byte[] hmacSha1(String secret, String data) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA1");
    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
    return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
  }
}
