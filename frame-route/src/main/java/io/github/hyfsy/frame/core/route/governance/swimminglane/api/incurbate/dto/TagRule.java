package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto;

import java.util.ArrayList;
import java.util.List;

public class TagRule {

    private Long id;
    private String name;
    private String tag; // _base
    private int status; // 0/1/2 0关闭1开启
    // 请求内容无法用于灰度识别且遗留系统也无法进行改造时，可以采用此种退化的灰度模式。
    // 标签路由优先采用流量规则里的路由条件，如果满足该流量规则，则会去该规则对应标签的Pod，否则按照流量比例去对应标签的Pod。
    private int rate; // 百分比
    private boolean remove = true; // default true in tag route
    private boolean enabled = true;
    // TODO experiment, not in document
    private boolean keepTransfer = false; // 如果需要使用全链路流控，请打开是否链路传递开关。
    private Rules rules;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getRate() {
        return rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    public boolean isRemove() {
        return remove;
    }

    public void setRemove(boolean remove) {
        this.remove = remove;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isKeepTransfer() {
        return keepTransfer;
    }

    public Rules getRules() {
        if (this.rules == null) {
            this.rules = new Rules();
        }
        return rules;
    }

    public void setRules(Rules rules) {
        this.rules = rules;
    }

    public static class Rules {
        private List<SpringCloudRule> springcloud;
        private List<DubboRule> dubbo;

        public List<SpringCloudRule> getSpringcloud() {
            if (this.springcloud == null) {
                this.springcloud = new ArrayList<>();
            }
            return springcloud;
        }

        public void setSpringcloud(List<SpringCloudRule> springcloud) {
            this.springcloud = springcloud;
        }

        public List<DubboRule> getDubbo() {
            if (this.dubbo == null) {
                this.dubbo = new ArrayList<>();
            }
            return dubbo;
        }

        public void setDubbo(List<DubboRule> dubbo) {
            this.dubbo = dubbo;
        }
    }
    public static class SpringCloudRule {
        private String appId;
        private int priority; // 1-100
        private List<String> paths; // Nullable
        private String condition; // AND/OR
        private List<RestItem> restItems;
        private String triggerPolicy; // CONTENT PERCENT
        private boolean enable;
        // private App appId; // 指定具体应用实例
        private List<String> tags;

        public String getAppId() {
            return appId;
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }

        public List<String> getPaths() {
            if (this.paths == null) {
                this.paths = new ArrayList<>();
            }
            return paths;
        }

        public void setPaths(List<String> paths) {
            this.paths = paths;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }

        public List<RestItem> getRestItems() {
            if (this.restItems == null) {
                this.restItems = new ArrayList<>();
            }
            return restItems;
        }

        public void setRestItems(List<RestItem> restItems) {
            this.restItems = restItems;
        }

        public String getTriggerPolicy() {
            return triggerPolicy;
        }

        public void setTriggerPolicy(String triggerPolicy) {
            this.triggerPolicy = triggerPolicy;
        }

        public boolean isEnable() {
            return enable;
        }

        public void setEnable(boolean enable) {
            this.enable = enable;
        }

        public List<String> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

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

            public String getType() {
                return type;
            }

            public void setType(String type) {
                this.type = type;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getCond() {
                return cond;
            }

            public void setCond(String cond) {
                this.cond = cond;
            }

            public String getValue() {
                return value;
            }

            public void setValue(String value) {
                this.value = value;
            }

            public String getOperator() {
                return operator;
            }

            public void setOperator(String operator) {
                this.operator = operator;
            }

            public List<String> getNameList() {
                if (this.nameList == null) {
                    this.nameList = new ArrayList<>();
                }
                return nameList;
            }

            public void setNameList(List<String> nameList) {
                this.nameList = nameList;
            }

            public String getDatum() {
                return datum;
            }

            public void setDatum(String datum) {
                this.datum = datum;
            }

            public int getDivisor() {
                return divisor;
            }

            public void setDivisor(int divisor) {
                this.divisor = divisor;
            }

            public int getRemainder() {
                return remainder;
            }

            public void setRemainder(int remainder) {
                this.remainder = remainder;
            }

            public int getRate() {
                return rate;
            }

            public void setRate(int rate) {
                this.rate = rate;
            }
        }
    }
    public static class DubboRule {
        // private int priority; // 1-100
        // private List<String> paths; // Nullable
        private String appId;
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

        public String getAppId() {
            return appId;
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }

        public List<ArgumentItem> getArgumentItems() {
            if (this.argumentItems == null) {
                this.argumentItems = new ArrayList<>();
            }
            return argumentItems;
        }

        public void setArgumentItems(List<ArgumentItem> argumentItems) {
            this.argumentItems = argumentItems;
        }

        public String getTriggerPolicy() {
            return triggerPolicy;
        }

        public void setTriggerPolicy(String triggerPolicy) {
            this.triggerPolicy = triggerPolicy;
        }

        public boolean isEnable() {
            return enable;
        }

        public void setEnable(boolean enable) {
            this.enable = enable;
        }

        public List<String> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getServiceName() {
            return serviceName;
        }

        public void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }

        public String getGroup() {
            return group;
        }

        public void setGroup(String group) {
            this.group = group;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getMethodName() {
            return methodName;
        }

        public void setMethodName(String methodName) {
            this.methodName = methodName;
        }

        public List<String> getParamTypes() {
            if (this.paramTypes == null) {
                this.paramTypes = new ArrayList<>();
            }
            return paramTypes;
        }

        public void setParamTypes(List<String> paramTypes) {
            this.paramTypes = paramTypes;
        }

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

            public String getCond() {
                return cond;
            }

            public void setCond(String cond) {
                this.cond = cond;
            }

            public String getOperator() {
                return operator;
            }

            public void setOperator(String operator) {
                this.operator = operator;
            }

            public List<String> getNameList() {
                if (this.nameList == null) {
                    this.nameList = new ArrayList<>();
                }
                return nameList;
            }

            public void setNameList(List<String> nameList) {
                this.nameList = nameList;
            }

            public String getDatum() {
                return datum;
            }

            public void setDatum(String datum) {
                this.datum = datum;
            }

            public int getDivisor() {
                return divisor;
            }

            public void setDivisor(int divisor) {
                this.divisor = divisor;
            }

            public int getRemainder() {
                return remainder;
            }

            public void setRemainder(int remainder) {
                this.remainder = remainder;
            }

            public int getRate() {
                return rate;
            }

            public void setRate(int rate) {
                this.rate = rate;
            }

            public int getIndex() {
                return index;
            }

            public void setIndex(int index) {
                this.index = index;
            }

            public String getExpr() {
                return expr;
            }

            public void setExpr(String expr) {
                this.expr = expr;
            }

            public String getValue() {
                return value;
            }

            public void setValue(String value) {
                this.value = value;
            }
        }
    }
}
