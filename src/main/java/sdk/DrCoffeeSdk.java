package sdk;

import sdk.client.OpenApiClient;
import java.util.List;
import java.util.Map;

/**
 * DrCoffee SDK
 * 提供 Token 获取/刷新方法 + GET/POST 请求方法
 * SDK 不管理 token，由调用者负责传入 token
 */
public class DrCoffeeSdk {

  private final OpenApiClient client;

  public DrCoffeeSdk(String clientId, String secretKey, String baseUrl) {
    this.client = new OpenApiClient(clientId, secretKey, baseUrl);
  }

  /** 获取 token 原始 JSON */
  public String fetchToken() {
    return client.postRaw("/v1/api-gateway/internal/token/endpoint", null, null, null);
  }

  /** GET 请求，返回原始 JSON */
  public String get(String endpoint, Map<String, List<String>> queryParams, String token) {
    Map<String, String> headers = Map.of(
        "Authorization", "Bearer " + token,
        "Content-Type", "application/json"
    );
    return client.getRaw(endpoint, queryParams, headers);
  }

  /** POST 请求，返回原始 JSON */
  public String post(String endpoint, String body, Map<String, List<String>> queryParams, String token) {
    Map<String, String> headers = Map.of(
        "Authorization", "Bearer " + token,
        "Content-Type", "application/json"
    );
    return client.postRaw(endpoint, body, queryParams, headers);
  }
}
