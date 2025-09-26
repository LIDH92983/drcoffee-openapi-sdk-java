import sdk.DrCoffeeSdk;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainTestSdk {
  public static void main(String[] args) {
    DrCoffeeSdk sdk = new DrCoffeeSdk(
        "client-20250324140412-71687eaf07fc6000c8b44200cf6dcfcc5763bb8f1df767bec30a665ab26a14",
        "8JVZ2IO0PPQHUOKNNHS0GZTZ9ABRPPC5N6WFXIZYI9W",
        "https://test.t8s.dr-coffee.cn"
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
