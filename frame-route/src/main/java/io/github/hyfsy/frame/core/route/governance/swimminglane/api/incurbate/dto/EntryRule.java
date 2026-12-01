package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto;

import java.util.ArrayList;
import java.util.List;

public class EntryRule {

    /**
     * 1-100
     */
    private Integer priority;
    private List<String> paths;
    /**
     * AND/OR
     */
    private String condition;
    private List<RestItem> restItems;

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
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

    public static class RestItem {
        /**
         * header/cookie/param
         */
        private String type;
        private String name;
        /**
         * == != > < >= <= in %（hash(get(key)) % 100 < value） regex
         */
        private String cond;
        private String value;
        /**
         * rawvalue：取原值
         * mod：取模
         * list：列表取值
         */
        private String operator;
        /**
         * 匹配列表
         */
        private List<String> nameList;
        /**
         * 数值
         */
        private String datum;
        /**
         * 除数
         */
        private int divisor;
        /**
         * 余数
         */
        private int remainder;
        /**
         * 百分比
         */
        private int rate;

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
