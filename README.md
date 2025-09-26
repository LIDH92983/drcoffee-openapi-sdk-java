DrCoffee Java SDK

DrCoffee Java SDK 提供轻量化的 HTTP 接口封装，支持 Token 获取/刷新 以及 GET/POST 请求。SDK 不自动管理 token，调用方负责传入 token 并控制缓存策略。

SDK 设计目标：

简单易用

不依赖 JSON 库

仅封装请求逻辑，返回原始 JSON 字符串

📦 Maven 安装

如果你将 SDK 打包上传到 Maven 仓库，可通过如下方式引入：

<dependency>
  <groupId>com.drcoffee</groupId>
  <artifactId>drcoffee-openapi-java</artifactId>
  <version>1.0.0</version>
</dependency>


如果直接使用 JAR 包，可将 drcoffee-openapi-java-1.0.0.jar 添加到项目 lib 目录，并配置到 classpath。

🛠 快速使用示例
1. 初始化 SDK
   import sdk.DrCoffeeSdk;

DrCoffeeSdk sdk = new DrCoffeeSdk(
"your-client-id",
"your-secret-key",
"https://test.t8s.dr-coffee.cn"
);

2. 获取 Token
   String tokenJson = sdk.fetchToken();
   System.out.println("Token JSON 原始返回: " + tokenJson);

// 简单解析 data 字段（原始 JSON）
String token = tokenJson.replaceAll(".*\"data\"\\s*:\\s*\"([^\"]+)\".*", "$1");
System.out.println("Token: " + token);

3. GET 请求
   Map<String, List<String>> queryParams = new HashMap<>();
   String getResponse = sdk.get("/v1/equipment/device/union", queryParams, token);
   System.out.println("GET 返回原始 JSON: " + getResponse);

4. POST 请求
   String postResponse = sdk.post("/v1/other/endpoint", "{}", null, token);
   System.out.println("POST 返回原始 JSON: " + postResponse);

⚡ 特性

轻量：不依赖任何 JSON 库

灵活：SDK 不管理 token，由调用方控制获取和刷新

统一封装：GET/POST 请求接口封装，减少重复代码

⚠️ 注意事项

SDK 仅封装请求和 Token 获取逻辑，不解析 JSON，调用方自行处理 JSON。

Token 缓存策略由业务系统控制，例如缓存 1 小时后刷新。

确保 clientId、secretKey 与 baseUrl 正确，否则请求会失败。

GET/POST 接口的返回结果都是 原始 JSON 字符串，需要调用方自行解析。

📂 项目结构
drcoffee-openapi-java/
├── pom.xml
├── README.md
├── src/
│   ├── sdk/
│   │   └── DrCoffeeSdk.java
│   ├── client/
│   │   └── OpenApiClient.java
│   └── exception/
│       └── ApiException.java
└── target/
└── drcoffee-openapi-java-1.0.0.jar

🔗 GitHub

仓库地址：https://gitee.com/loenli/drcoffee-openapi-java

提交方式：Maven/Gradle 或直接下载 JAR 使用