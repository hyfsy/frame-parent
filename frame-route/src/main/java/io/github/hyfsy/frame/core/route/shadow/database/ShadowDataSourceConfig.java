package io.github.hyfsy.frame.core.route.shadow.database;


import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class ShadowDataSourceConfig {
    private boolean enabled;
    private int type; // 0影子库 1影子表 2影子库+影子表

    private String url;
    private String username;
    private String schema;

    private String shadowUrl;
    private String shadowUsername;
    private String shadowPassword;
    private String shadowSchema;
    private String shadowDriverClassName;
    private Map<String, String> properties;
    private Map<String, String> shadowTables = new LinkedHashMap<>();

    private Boolean shadowDatabaseWithShadowTable;
    private Boolean shadowDatabaseWithShadowSchema;
    private String shadowPrefix = ShadowConstants.PREFIX;

    public String getShadowTable(String bizTable) {
        return shadowTables.get(bizTable);
    }

    public boolean isShadowDatabase() {
        return type == 0 || type == 2;
    }

    public boolean isShadowDatabaseWithTable() {
        return type == 2;
    }

    public boolean isShadowTable() {
        return type == 1;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getShadowUrl() {
        return shadowUrl;
    }

    public void setShadowUrl(String shadowUrl) {
        this.shadowUrl = shadowUrl;
    }

    public String getShadowUsername() {
        return shadowUsername;
    }

    public void setShadowUsername(String shadowUsername) {
        this.shadowUsername = shadowUsername;
    }

    public String getShadowPassword() {
        return shadowPassword;
    }

    public void setShadowPassword(String shadowPassword) {
        this.shadowPassword = shadowPassword;
    }

    public String getShadowSchema() {
        return shadowSchema;
    }

    public void setShadowSchema(String shadowSchema) {
        this.shadowSchema = shadowSchema;
    }

    public String getShadowDriverClassName() {
        return shadowDriverClassName;
    }

    public void setShadowDriverClassName(String shadowDriverClassName) {
        this.shadowDriverClassName = shadowDriverClassName;
    }

    public Map<String, String> getProperties() {
        if (this.properties == null) {
            this.properties = new HashMap<>();
        }
        return properties;
    }

    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    public Map<String, String> getShadowTables() {
        if (this.shadowTables == null) {
            this.shadowTables = new HashMap<>();
        }
        return shadowTables;
    }

    public void setShadowTables(Map<String, String> shadowTables) {
        this.shadowTables = shadowTables;
    }

    public Boolean isShadowDatabaseWithShadowTable() {
        return shadowDatabaseWithShadowTable;
    }

    public void setShadowDatabaseWithShadowTable(Boolean shadowDatabaseWithShadowTable) {
        this.shadowDatabaseWithShadowTable = shadowDatabaseWithShadowTable;
    }

    public Boolean isShadowDatabaseWithShadowSchema() {
        return shadowDatabaseWithShadowSchema;
    }

    public void setShadowDatabaseWithShadowSchema(Boolean shadowDatabaseWithShadowSchema) {
        this.shadowDatabaseWithShadowSchema = shadowDatabaseWithShadowSchema;
    }

    public String getShadowPrefix() {
        return shadowPrefix;
    }

    public void setShadowPrefix(String shadowPrefix) {
        this.shadowPrefix = shadowPrefix;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShadowDataSourceConfig that = (ShadowDataSourceConfig) o;
        return type == that.type && shadowDatabaseWithShadowTable == that.shadowDatabaseWithShadowTable && shadowDatabaseWithShadowSchema == that.shadowDatabaseWithShadowSchema && Objects.equals(url, that.url) && Objects.equals(username, that.username) && Objects.equals(schema, that.schema) && Objects.equals(shadowUrl, that.shadowUrl) && Objects.equals(shadowUsername, that.shadowUsername) && Objects.equals(shadowPassword, that.shadowPassword) && Objects.equals(shadowSchema, that.shadowSchema) && Objects.equals(shadowDriverClassName, that.shadowDriverClassName) && Objects.equals(properties, that.properties) && Objects.equals(shadowTables, that.shadowTables) && Objects.equals(shadowPrefix, that.shadowPrefix);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, url, username, schema, shadowUrl, shadowUsername, shadowPassword, shadowSchema, shadowDriverClassName, properties, shadowTables, shadowDatabaseWithShadowTable, shadowDatabaseWithShadowSchema, shadowPrefix);
    }
}
