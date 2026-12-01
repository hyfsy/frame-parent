package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.test;

import java.io.InputStream;
import java.util.List;

/*
全链路灰度/标签路由/金丝雀发布 三者功能冲突
AsyncExecutionInterceptor
TaskScheduler
TaskExecutor

可以通过添加环境变量或Java启动参数的方式使用异步透传扫描包能力，实现异步任务的流量标签透传。
这种能力涉及到的Runnable、Callable和Supplier接口在创建新对象时会自动捕获当前线程调用链的上下文，并在异步线程中执行时使用该调用链上下文，实现灰度流量标的全链路透传。
-Dprofiler.thread.match.package="com.alibaba.mse.brightroar.console.service"
如需添加多个异步透传扫描包，可以使用半角逗号（,）分隔。
AsyncConfigurer
AsyncExecutionInterceptor

标签路由仅可以做到单跳灰度
该任务还需要调用下游的微服务或消息等服务，并且也希望调用灰度的节点，则可以把所有服务加入到灰度泳道里，会自动进行全链路的灰度，如下图所示。

xxljob优雅下线：https://help.aliyun.com/zh/mse/use-cases/how-to-enable-xxl-job-graceful-shutdown


当匹配条件一致时，创建时间早的路由会生效


无损下线，黑名单支持配置ip/port/id及通配符形式

 */


/*
入口应用
微服务体系内的流量入口。入口应用可以是Spring Cloud Gateway、Netflix Zuul Gateway引擎类型网关或者Spring Boot、Spring MVC、Dubbo应用。

泳道
为相同版本应用定义的一套隔离环境。只有满足了流控路由规则的请求流量才会路由到对应泳道里的打标应用。一个应用可以属于多个泳道，一个泳道可以包含多个应用，应用和泳道是多对多的关系。

泳道组
泳道的集合。泳道组的作用主要是为了区分不同团队或不同场景。


加入全链路流量控制的应用，将不再支持金丝雀发布。
在所有地域下最多能创建20个泳道组；在每个泳道组内，最多能创建50个泳道。

一个微服务空间内，最多创建2个泳道组。

以Java网关作为全链路灰度入口时，MSE支持两种泳道模式。
以云原生API网关作为全链路灰度入口时，MSE支持两种泳道灰度模式。
以云原生网关作为全链路灰度入口时，MSE支持两种泳道灰度模式。
自定义网关，不支持？
按请求内容灰度：当请求内容可以用于灰度识别时，建议采用此种灰度模式。如果不可以，也强烈建议您通过系统改造增加此类灰度标识，以便获得更好的灰度效果。比如，可以保持灰度请求前后的一致性。
按比例路由灰度：当请求内容无法用于灰度识别且遗留系统也无法进行改造时，可以采用此种退化的灰度模式。该模式有一定弊端，可能导致同一来源的请求进入不同泳道，而造成灰度请求前后行为的不一致。
泳道路由模式在一个泳道组中需要保持一致。您只有在创建泳道组中第一条泳道时可以调整网关路由规则Path和泳道路由模式。



 */


public class Config2 {
    private List<Region> regions;
    public static class Region {
        private List<Namespace> namespaces;
    }
    public static class Namespace { // tenant
        private String name; // regionId:namespaceName
        private List<App> apps;
        private List<SwimmingLaneGroup> swimmingLaneGroups;
        private List<MockRule> mockRules;
    }
    public static class App {

        private String name;
        // private Canary canary;
        // private List<Group> groups;
        // private Scheduler scheduler;
        private List<TagRoute> tagRoutes;
        public static class Group {
            // private String selector; // k8s selector instance ids
            public static class JvmConfig {
                private String options; // jvm param, add tag param
            }
            // override from app.xxx
            public static class ContainerConfig {
                private int httpPort; // override app.port
                private String contextPath;
                private boolean useBodyEncoding; // tomcat useBodyEncodingForURI
                private int maxThreads;
                private String uriEncoding; // URI 编码方式，支持 ISO-8859-1、GBK、GB2312 和 UTF-8。
            }
            private String labels;
        }
        public static class Scheduler {
            private boolean enabled;
            private boolean specifyApp;
            private App schedulerApp; // default current app
        }

        // ==============================

        private String description;
        private int port;
        // War 代表 WAR 包部署。
        // FatJar 代表 JAR 包部署。
        // Image 代表镜像部署。
        // 空代表未部署。
        private String ApplicationType;
        private boolean EnableUrlCheck;
        private boolean EnablePortCheck;
        private String HealthCheckUrl;
        private List<String> logDirs;
    }
    @Deprecated
    public static class Canary {
        private String uploadJarFileMode; // jar-file or jar-url
        private String jarUrl;
        private InputStream jarFile;
        private String version; // input or timestamp as version
        private String description;
        private PublishStrategy publishStrategy;
        private String flowType; // content or ratio
        private ContentRule contentRule;
        private RatioRule ratioRule;
        public static class PublishStrategy {
            private String group; // appName or all
            private String batchSize; // instance count / batch size = one publish count
            private String triggerType; // auto or manu
            private Long autoTriggerWaitTime; // auto setting, wait time per batch， 不等待和1~5分钟。
            private String javaEnvironment; // version
        }
        public static class RatioRule {
            private int ratio;
        }
        public static class SchedulerRule { // only scheduler.enabled else RatioRule
            private boolean application;
            private int flowRatio;
            private boolean scheduler;
            private List<String> scheduleTasks; // all
            private int scheduleRatio;
        }
        // 必须的，所以默认enabled=true
        public static class ContentRule {
            private String name;
            private String protocolType; // spring cloud or dubbo
            private String path;
            private String conditionType; // all or any
            private List<Condition> conditions;
            public static class Condition {
                private String type; // parameter/header/cookie、dubbo only parameter、TagRoute support body
                private String name;
                private String expr;
                private String value;
            }
        }
    }
    public static class TagRoute {
        private String name;
        private String description;
        private String tag;
        private int status; // 0/1/2 0关闭1开启
        // 请求内容无法用于灰度识别且遗留系统也无法进行改造时，可以采用此种退化的灰度模式。
        // 标签路由优先采用流量规则里的路由条件，如果满足该流量规则，则会去该规则对应标签的Pod，否则按照流量比例去对应标签的Pod。
        private int rate; // 百分比
        public boolean enabled = true;
        // private boolean isFull; // 如果需要使用全链路流控，请打开是否链路传递开关。
        private Rules rules;
        // private String flowType; // content or ratio
        // private ContentRule contentRule;
        // public static class ContentRule {
        //     private String protocolType; // spring cloud or dubbo
        //     private String path;
        //     private String conditionType; // all or any
        //     private List<Condition> conditions;
        //     public static class Condition {
        //         private String type; // parameter/header/cookie、dubbo only parameter、TagRoute support body
        //         private String name;
        //         private String expr;
        //         private String value;
        //     }
        // }
        public static class Rules {
            private List<SpringCloudRule> springcloud;
            private List<DubboRule> dubbo;
        }
        public static class SpringCloudRule {
            private String appId;
            private int priority; // 1-100
            private List<String> paths; // Nullable
            private String condition; // AND/OR 下面 items 各项中的逻辑运算关系。可选 AND 或者 OR。
            private List<RestItem> restItems;
            private String triggerPolicy; // CONTENT PERCENT
            private boolean enable;
            // private App appId; // 指定具体应用实例
            private List<String> tags;
            public static class RestItem {
                private String type; // header/cookie/param、dubbo only parameter
                private String name;
                private String cond; // == != > < >= <=  (没有in 没有 %（hash(get(key)) % 100 < value） 没有regex)
                private String value;
                // 值的类型。 可取值范围：
                // rawvalue：取原值。
                // mod：取模。
                // list：列表取值。
                private String operator; // rawvalue

                // ==================

                private List<String> nameList; // 匹配列表 list 操作符需要的字段。
                private String datum; // 数值 rawvalue 等操作符需要比较的值。
                private int divisor; // 除数 mod 操作符需要的字段，除数。
                private int remainder; // 余数 百分比操作需要的字段，百分比值。
                private int rate; // 百分比 比例规则，20% 的流量路由到该标签对应的节点。
            }
        }
        public static class DubboRule {
            private String appId;
            // private int priority; // 1-100
            // private List<String> paths; // Nullable
            private String condition; // AND/OR
            private List<ArgumentItem> argumentItems;
            private String triggerPolicy; // CONTENT PERCENT
            private boolean enable;
            // private App appId; // 指定具体应用实例
            private List<String> tags;
            private String serviceName;
            private String group;
            private String version;
            private String methodName;
            private List<String> paramTypes;
            public static class ArgumentItem {
                // private String type; // header/cookie/param、dubbo only parameter
                // private String name;
                private String cond; // == != > < >= <=  (没有in 没有 %（hash(get(key)) % 100 < value） 没有regex)
                // 值的类型。 可取值范围：
                // rawvalue：取原值。
                // mod：取模。
                // list：列表取值。
                private String operator; // rawvalue

                // ==================

                private List<String> nameList; // 匹配列表 list 操作符需要的字段。
                private String datum; // 数值 rawvalue 等操作符需要比较的值。
                private int divisor; // 除数 mod 操作符需要的字段，除数。
                private int remainder; // 余数 百分比操作需要的字段，百分比值。
                private int rate; // 百分比 比例规则，20% 的流量路由到该标签对应的节点。

                private int index; // 参数位置，从 0 开始。
                private String expr;
                private String value; // 比较的值。表达式得到的值会跟这个值比较。如果 operator 是 list 白名单，value 的值用 "," 分隔，比如 1,2,3。
            }
        }
    }
    public static class MockRule {
        private String name;
        private String ProviderAppName;
        private String ProviderAppId;
        private String ExtraJson; // 描述
        private List<SpringCloudMockItem> ScMockItems; // 入参数，支持 JSON 格式。
        private String DubboMockItems; // 回收站中的项目。
        private List<ConsumerApp> ConsumerAppIds;
        private boolean Enable;
        private long MockType; /* 0 15：15ms 30：30ms 60：60ms 120：120ms */
        public static class ConsumerApp {
            private String appName;
            private String appId;
        }
        public static class SpringCloudMockItem {
            private String oper; // return+json
            private String path;
            private String value;
            private String method; // GET
            private String condition; // AND OR
            private long timeout; // 1
            private List<ArgumentMockItem> argumentMockItems;
            public static class ArgumentMockItem {
                private String type; // header/cookie/param
                private String name;
                private String value;
                private String cond;
                private String operator;
            }
        }
        public static class DubboMockItem {

        }
    }
    public static class SwimmingLaneGroup { // official: Lane
        private String name;
        private String entryType = "App"; // or Gateway fix 入口应用（在EDAS部署应用/网关） 入口网关（微服务网关）
        private App entryApp;
        private Gateway entranceGateway;
        private List<App> apps;
        private List<SwimmingLane> swimmingLanes;

        // ================================

        private boolean MessageQueueGrayEnable;
        private String MessageQueueFilterSide; // Server/Client
        private boolean RecordCanaryDetail; // 是否开启记录请求详情。
        // 路由 ID 列表（以云原生网关为入口时，在创建泳道组的泳道前，需调用本接口传入选择的云原生网关路由 ID 列表）
        private List<Long> RouteIds;
        // 0: 按请求内容路由
        // 1: 按比例路由
        private int CanaryModel;
    }
    public static class Gateway {

    }
    public static class SwimmingLane { // official: FlowControlLane
        private String name;
        // 该泳道内的匹配的流量去往的目标标签。
        // 用来给请求打标，符合条件的请求经过网关应用时，会被打上此处指定的标记
        private String tag; // 页面未看到，只有api里有 8202e09（EDAS没有用，但MSE用到了）
        private String flowType; // content or ratio
        // private ContentRule contentRule;
        // private RatioRule ratioRule;

        private boolean enable;

        // 您还可以为每条网关path分别设置不同的流量比例，开启该功能时，您需要注意该每条path当前在所有泳道组中配置的流量比例总和不应超过100%。
        // private int percentage;

        public static class RatioRule {
            private int ratio;
        }
        // 必须的，所以默认enabled=true
        public static class ContentRule {
            private String name;
            private String protocolType; // spring cloud or dubbo
            private String path;
            private String conditionType; // all or any
            private List<Condition> conditions;
            public static class Condition {
                private String type; // parameter/header/cookie、dubbo only parameter、TagRoute support body
                private String name;
                private String expr;
                private String value;
            }
        }


        private boolean enableRules = true;
        private List<EntryRule> entryRules;

        // private String path;
        // private String service; // dubbo
        // private String method; // dubbo
        // private String conditionType; // all or any
        // private List<Condition> conditions;
        // public static class Condition {
        //     private String type; // parameter/header/cookie、dubbo only parameter
        //     private String name;
        //     private String expr;
        //     private String value;
        // }
        public static class EntryRule {
            private int priority; // 1-100
            private List<String> paths; // Nullable spring cloud
            private String condition; // AND/OR
            private List<RestItem> restItems;
            public static class RestItem {
                private String type; // header/cookie/param、dubbo only parameter
                private String name;
                private String cond; // == != > < >= <= in %（hash(get(key)) % 100 < value） regex
                private String value;
                // 值的类型。 可取值范围：
                // rawvalue：取原值。
                // mod：取模。
                // list：列表取值。
                private String operator; // rawvalue

                // ==================

                private List<String> NameList; // 匹配列表
                private String Datum; // 数值
                private int Divisor; // 除数
                private int Remainder; // 余数
                private int Rate; // 百分比
            }
        }

        // 网关路由信息（使用云原生网关为入口时使用）
        private GatewaySwimmingLaneRoute GatewaySwimmingLaneRoute;
        private String GatewaySwimmingLaneRouteJson;

        public static class GatewaySwimmingLaneRoute {
            private Long GatewayId;
            private String GatewayUniqueId;
            // 路由 ID 列表，网关级别生效可不填
            private List<Long> RouteIdList;
            private Integer CanaryModel;
            private List<Condition> conditions;

            public static class Condition {
                private String name;
                // header：Header
                // param：Parameter
                private String value;
                private String type;
                // PRE：前缀匹配
                // EQUAL：精确匹配
                // ERGULAR：正则匹配

                // 如果您使用老版本的全链路灰度（swimversion 为 0，使用标签路由和灰度路由），支持：
                // PRE：前缀匹配
                // ERGULAR：正则匹配
                // EQUAL：精准匹配
                //
                // 如果您使用新版本的全链路灰度（swiminversion 为 1 或 2，使用单服务路由），支持：
                // PRE：前缀匹配
                // regexp：正则匹配
                // ==
                // !=
                // list ：in
                // % ：百分比
                // 新版全链路灰度和旧版全链路灰度功能一样，性能更强、配置更简单，请您迁移至新版全链路灰度
                private String cond;
                private List<String> nameList;
                private int Percentage; // 流量比例（按比例路由使用，取值 0-100）
                private String Condition; // AND、OR
            }
        }
    }

    // 名词
    // LaneEntry -> LaneHttpRoute -> Lane

}
