

# 灰度开关

基于 [ahas-switch-client](https://repo1.maven.org/maven2/com/alibaba/csp/ahas-switch-client/) 兼容原生Nacos配置中心的灰度开关配置



## 1. 依赖

引入依赖：
```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-switch</artifactId>
</dependency>
```



## 2. 使用

1、配置注册：

```java
@NameSpace(nameSpace = "test")
@Switch
public class TestSwitch {

    @AppSwitch(des = "测试配置")
    public static boolean gray = false;

    @AppSwitch(des = "list测试配置")
    public static List<Object> list = new ArrayList<>();

    @AppSwitch(des = "map测试配置")
    public static Map<String, Object> map = new HashMap<>();

    @Value("${springValue:}")
    public String sv;

    @Autowired
    public Prop sp;

    @Data
    @Component
    @ConfigurationProperties("test2")
    public static class Prop {
        private int i;
        private String s;
    }
}
```



2、配置使用：

```java
@RestController
public class TestSwitchApi {

    @Autowired
    private TestSwitch swh;

    @RequestMapping("/switch")
    public String testSwitch() {
        String rtn = String.format("gray: %s\nlist: %s\nmap: %s \nspringValue: %s\nspringProperties: %s\n",
            TestSwitch.gray, TestSwitch.list, TestSwitch.map, swh.sv, swh.sp);
        return rtn;
    }
}
```

访问请求：

```shell
curl http://localhost:8080/switch
```





3、配置变更：

3.1、Nacos添加配置：

namespace 和 group 为本地 nacos 的配置，dataId 默认为 `switch.yaml`

```yaml
# switch.yaml
demo-service: # 应用名
  global: # 标签名
    test.gray: false # 命名空间.字段名
    test.list:
      - a
    test.map:
      a: a11
    # @Value 和 @ConfigurationProperties 无法指定命名空间，默认为全类名
    io.github.hyfsy.frame.examples.service.config.TestSwitch.sv: true
    io.github.hyfsy.frame.examples.service.config.TestSwitch$Prop.i: 1
    io.github.hyfsy.frame.examples.service.config.TestSwitch$Prop.s: "\"abc\""
  gray: # 本地灰度标签名
    test.gray: true
```

3.2、本地添加配置：

application.properties:

```properties
spring.application.name: demo-service
spring.cloud.nacos.discovery.metadata.tag: gray
```

3.3、变更配置：

- 修改nacos上demo-service服务的global标签配置可看到demo-service服务下的所有实例配置都更新

- 修改nacos上demo-service服务的gray标签配置可看到demo-service服务下存在gray标签的实例配置都更新



4、配置变更监听（全局配置）：

```java
@SwitchListener
public class TestSwitchListener implements Listener {
    @Override
    public void valueChange(String appName, String nameSpace, String name, String value) {
        // receive modify notification, ie: uses for audit
        System.out.printf("valueChange %s-%s-%s-%s%n", appName, nameSpace, name, value);
    }
}
```



5、配置变更回调（单个`@AppSwitch`配置）：

```java
@NameSpace(nameSpace = "test")
@Switch
public class TestSwitch {
    @AppSwitch(des = "测试配置", callback = TestSwitchCallback.class)
    public static Map<String, String> logLevels = new HashMap<>();
}

public class TestSwitchCallback implements SwitchCallback<Void> {
    // no return value
    @Override
    public Void excute(String nameSpace, String name, String value) {
        // use config to do something, ie: change log levels
        return null;
    }
}
```





## 3. API接口



1、获取所有的应用名

```http
GET /v4/switch/getAppName
```

2、获取switch的版本

```http
GET /v4/switch/version
```

3、获取应用下所有的switch

```http
GET /v4/switch/view?appName=demo-service

# appName: 应用名
```

4、获取应用下所有switch的MD5摘要，用于校验配置变更

```http
GET /v4/switch/monitor?appName=demo-service

# appName: 应用名
```

5、获取应用下所有switch的详细内容

```http
GET /v4/switch/list?appName=demo-service

# appName: 应用名
```

6、获取应用下指定的switch

```http
GET /v4/switch/get?appName=demo-service&name=test.gray

# appName: 应用名
# name: 命名空间.字段名
```

7、设置应用下指定的switch的值

```http
POST /v4/switch/set?appName=demo-service&name=test.gray&value=false

# appName: 应用名
# name: 命名空间.字段名
# value: switch新值
```

8、添加应用下指定的switch的值（Collection、Map 使用，Map结构配置额外需要key参数）

```http
PUT /v4/switch/add?appName=demo-service&name=test.map&key="k1"&value=1

# appName: 应用名
# name: 命名空间.字段名
# key: map的key值，map结构的参数使用
# value: switch新值
```

9、删除应用下指定的switch的值（Collection、Map 使用，Map结构配置额外需要key参数）

```http
DELETE /v4/switch/remove?appName=demo-service&name=test.map&key="k1"&value="v1"

# appName: 应用名
# name: 命名空间.字段名
# key: map的key值，map结构的参数使用
# value: 匹配的switch值
```





## 4. 自定义配置

本地配置：

```yaml
frame:
  switch:
    data-id: switch.yaml # nacos默认dataId
    global-config-tag: global # 全局标签默认名称
    api-path: /v4/switch # switch api路径前缀
```





## 5. 参考



- https://help.aliyun.com/practice_detail/446890
- https://help.aliyun.com/practice_detail/447313



