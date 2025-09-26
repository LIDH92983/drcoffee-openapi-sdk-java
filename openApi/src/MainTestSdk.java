import sdk.DrCoffeeSdk;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainTestSdk {
  public static void main(String[] args) {
    // 创建 DrCoffee SDK 实例
    // clientId: 你在 DrCoffee 平台申请的客户端 ID
    // secretKey: 对应的客户端密钥
    // baseUrl: DrCoffee API 网关地址
    DrCoffeeSdk sdk = new DrCoffeeSdk(
        "your-client-id",      // 替换为实际 clientId
        "your-secret-key",     // 替换为实际 secretKey
        "host" // 替换为实际 API 网关地址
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
//    String postResponse = sdk.post("/v1/other/endpoint", "{}", null, token);
//    System.out.println("POST 返回原始 JSON: " + postResponse);
  }
}
