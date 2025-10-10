package sdk;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainTestSdk {
  public static void main(String[] args) {
    DrCoffeeSdk sdk = new DrCoffeeSdk(
        "xxxxxxxxxxxxxxxxxxxxxxxx",
        "xxxxxxxxxxxxxxxx",
        "xxxxxxxxxxxxxxxxxxxxxx"
    );

    // 获取 token
    String tokenJson = sdk.fetchToken();
    System.out.println("Token JSON 原始返回: " + tokenJson);

    // 简单解析 data 字段（原始 JSON 方式）
    String token = tokenJson.replaceAll(".*\"data\"\\s*:\\s*\"([^\"]+)\".*", "$1");
    System.out.println("Token: " + token);

    // GET 请求
    Map<String, List<String>> queryParams = new HashMap<>();
    String getResponse = sdk.get("/v1/equipment/device/union", queryParams, token);
    System.out.println("GET 返回原始 JSON: " + getResponse);

    // POST 请求
    String postResponse = sdk.post("/v1/equipment/device/union", "{}", null, token);
    System.out.println("POST 返回原始 JSON: " + postResponse);
  }
}
