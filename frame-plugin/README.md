# 插件

## 1. 插件制作方

1、添加api模块包供扩展方使用

1.1、引入依赖：

```xml
<!-- 插件api模块 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-plugin-api</artifactId>
</dependency>
```

1.2、添加自定义插件接口

```java
/**
 * 接口内可编写扩展需要的能力，此处表示仅获取基本的插件描述信息
 */
public interface TestPlugin extends Plugin {
    String getDescription();
}
```



2、主服务内添加插件相关功能

2.1、引入依赖

```xml
<!-- 上面编写的api模块 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>demo-plugin-api</artifactId>
</dependency>
<!-- 插件核心模块 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-plugin-core</artifactId>
</dependency>
```

2.2、实现自定义插件的启禁用逻辑：

```java
/**
 * 简单的打印逻辑
 */
@Component
public class DemoPluginControl implements PluginControl<TestPlugin> {
    @Override
    public void enable(TestPlugin plugin) {
        System.out.println("插件启用：" + plugin.getDescription());
    }
    @Override
    public void disable(TestPlugin plugin) {
        System.out.println("插件禁用：" + plugin.getDescription());
    }
}
```





## 2. 插件扩展方

1、引入依赖：

```xml
<!-- 上面编写的api模块 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>demo-plugin-api</artifactId>
</dependency>
```

2、实现插件接口：

```java
// 添加插件描述信息
@PluginDescription(
        chineseName = "测试插件",
        supportVersion = "1.0.0+",
        bizType = "test",
        dependencies = {},
        description = "测试用插件"
)
public class TestPluginImpl implements TestPlugin {

    private final long timestamp;

    public TestPluginImpl() {
        timestamp = System.currentTimeMillis();
    }

    @Override
    public String getDescription() {
        return toString(); // 简单的输出内容
    }

    @Override
    public String toString() {
        return "[name=" + name() + ", v=" + timestamp + "]";
    }
}
```

3、添加 services 文件

文件路径：

```
resources/
  META-INF/
    services/
      io.github.hyfsy.frame.plugin.api.Plugin
```

内容为插件的全类名，多个换行：

```
io.github.hyfsy.frame.plugin.demo.impl.TestPluginImpl
com.xxx.XxxPluginImpl
```

4、添加 `frame-plugin.config` 文件

文件路径：

```
resources/
  frame-plugin.config
```

内容为插件的描述信息，如：

```
chineseName=测试插件
version=1.0.0
supportVersion=1.0.0
bizType=pv
dependencies=aaa,bbb
description=测试描述
uuid=xxx
author=xxx
```



## 3. 插件接入

扩展插件打包后，默认放入到用户主目录内，例如：`C:\Users\{host_name}\.plugins`，会递归解析内嵌文件夹

可通过指定 `frame.plugin.load-dir` 调整默认路径

放入后，启用应用即可





## 4. 高级功能

### 4.1. 插件事件监听

可获取插件运行时的相关事件，实现 `StatusListener` 接口，注入到spring容器内

```java
public interface StatusListener {
    void onStatus(Status status);
}
```

状态对象信息

```java
public class Status {
    /** 发生时间 */
    private final Date date = new Date();
    /** 级别 */
    private String level;
    /** 类型 */
    private String type;
    /** 消息 */
    private String message;
    /** 插件信息 */
    private PluginInfo pluginInfo;
    /** 导致该状态产生的对象 */
    private Object origin;
    /** 异常信息，可能为空 */
    private Throwable exception;
}
```



> 插件控制器出现异常后，默认会打印异常错误信息，可通过指定 `frame.plugin.error-report-enabled=false` 关闭



### 4.2. 热刷新及升级回滚

参考 [API 接口](# 4.5. API 接口)

==接入spring后就不支持热刷新了==



### 4.3. 插件资源加载

可实现 `PluginResourceLoader` 接口，默认通过 services 的形式获取插件信息

```java
public interface PluginResourceLoader {
    List<PluginInfo> loadPlugins(ClassLoader classLoader, URL url);
}
```



### 4.4. 自控插件

对于一些希望插入进来就自己执行一些简单逻辑而不需要控制器的情况，也提供了额外的扩展接口支持

插件扩展方可实现 `BootablePlugin` 接口

```java
public interface BootablePlugin extends Plugin {
    default void init() {}
    default void destroy() {}
    void enable();
    void disable();
}
```



> 该功能默认开启，可通过指定 `frame.plugin.bootable-enabled` 关闭



### 4.5. API 接口

默认前缀 `/api/v4/plugin/**`，可通过 `frame.plugin.api-path` 调整

具体接口列表，参考：`PluginController`





## 5. Spring集成

### 5.1. 扩展插件指定方式

自定义插件实现可在 `META-INF/spring.factories` 内指定

```
io.github.hyfsy.frame.plugin.api.Plugin=\
  io.github.hyfsy.frame.plugin.demo.impl.TestControllerPlugin
```



### 5.2. 接口插件支持

添加自定义接口的插件实现：

```java
public class TestControllerPlugin implements ControllerPlugin {

    @Override
    public List<Class<?>> controllerClasses() {
        return Collections.singletonList(Controller1.class); // 指定自定义的接口类列表
    }
}
```



### 5.3. 插件内SpringBean

所有spring的bean对象都得通过自动配置的形式，否则无效

在 `META-INF/spring.factories` 内指定

```
org.springframework.boot.autoconfigure.EnableAutoConfiguration=\
  io.github.hyfsy.frame.plugin.demo.impl.SpringConfiguration
```

自动配置类：

```java
@Configuration
public class SpringConfiguration {

    @Bean
    public Controller1 controller1() {
        return new Controller1();
    }
}
```



## 6.其他

### 6.1. 插件实现jar包自动打包到插件目录

1、插件实现模块内添加插件：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-antrun-plugin</artifactId>
    <version>1.8</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals>
                <goal>run</goal>
            </goals>
            <configuration>
                <tasks>
                    <mkdir dir="${user.home}/.plugins"/>
                    <delete>
                        <fileset file="${user.home}/.plugins/${project.artifactId}-${project.version}.jar"/>
                    </delete>
                    <copy todir="${user.home}/.plugins">
                        <fileset file="${project.build.directory}/${project.artifactId}-${project.version}.jar"/>
                    </copy>
                </tasks>
            </configuration>
        </execution>
    </executions>
</plugin>
```

2、执行 `mvn package` 即可





