package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.test;

import java.io.InputStream;
import java.util.List;

/*
全链路灰度/标签路由/金丝雀发布 三者功能冲突
 */
public class Config {
    private List<Region> regions;
    public static class Region {
        private List<Namespace> namespaces;
    }
    public static class Namespace { // tenant
        private String name; // regionId:namespaceName
        private List<App> apps;
        private List<SwimmingLaneGroup> swimmingLaneGroups;
        private List<TagRoute> tagRoutes;
    }
    @Deprecated
    public static class TagRoute {
        private String name;
        private String description;
        private List<App> apps;
        private String tag;
        public boolean enabled = true;
        private boolean isFull; // 如果需要使用全链路流控，请打开是否链路传递开关。
        private String flowType; // content or ratio
        private ContentRule contentRule;
        private RatioRule ratioRule;
        public static class RatioRule {
            private int ratio;
        }
        public static class ContentRule {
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
    public static class App {

        private String name;
        private Canary canary;
        private List<Group> groups;
        private Scheduler scheduler;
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
        private ZoneConfig zone;
        public static class ZoneConfig {
            private boolean enabled;
            private int ratio; // 0-100
        }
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
    public static class SwimmingLaneGroup { // official: Lane
        private String name;
        private String entryType = "App"; // or Gateway fix 入口应用（在EDAS部署应用/网关） 入口网关（微服务网关）
        private App entryApp;
        private Gateway entranceGateway;
        private List<App> apps;
        private List<SwimmingLane> swimmingLanes;
    }
    public static class Gateway {

    }
    public static class SwimmingLane { // official: FlowControlLane
        private String name;
        // 该泳道内的匹配的流量去往的目标标签。
        // 用来给请求打标，符合条件的请求经过网关应用时，会被打上此处指定的标记
        private String tag; // 页面未看到，只有api里有 8202e09（EDAS没有用，但MSE用到了）
        // official: apps
        private List<App> acceptPutTagApps; // Nullable
        public boolean enableRules = true;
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
            private String path; // Nullable spring cloud
            private String condition; // AND/OR
            private List<RestItem> restItems;
            public static class RestItem {
                private String type; // header/cookie/param、dubbo only parameter
                private String name;
                private String cond; // == != > < >= <= in
                private String value;
                // 值的类型。 可取值范围：
                // rawvalue：取原值。
                // mod：取模。
                // list：列表取值。
                private String operator; // rawvalue
            }
        }
    }

    // 名词
    // LaneEntry -> LaneHttpRoute -> Lane

}
