

# 跨服务注册中心进行服务调用

客户端通过中心服务转发到多个nacos下的服务



## 服务端

1、配置 `bootstrap.yml`里的 `spring.cloud.nacos.discovery.server-addrs` 配置，指定NACOS服务注册中心地址，多个逗号分隔

2、启动center服务即可



## 客户端

1、配置 `CenterClientConfiguration`

2、转发调用
```java
public class TestController {

    @Resource
    private CenterClient client;

    @RequestMapping("/test/broadcast")
    public String broadcastToCenter() {
        String serviceId = "frame-center";
        String uri = "/api/v4/center/test";
        Map<String, String> headers = new HashMap<>();
        // headers.put("Content-Type", "application/json");
        String method = HttpMethod.GET.name();
        String body = "hello";
        CenterClient.CallOption callOption = new CenterClient.CallOption();
        callOption.setCallTopology(CallTopology.builder()
                .clusterAll() // 转发到所有nacos
                .excludeSelfCluster() // 排除当前nacos
                .instanceOne() // 每个集群下选择一个服务实例
                .excludeSelfInstance() // 排除当前服务实例
                .build());
        String response = client.request(method, uri, headers, body, callOption);
        System.out.println(response);
        return response;
    }
}
```

3、调用完，发现其他集群下的服务实例有被调用

