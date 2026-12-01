package io.github.hyfsy.frame.core.route.shadow.database;

import io.github.hyfsy.frame.core.route.shadow.database.util.DatabaseUtil;

import java.util.Map;

public class ShadowDataSourceConfigs {

    private boolean enabled;
    private boolean shadowDatabaseWithShadowTable;
    private boolean shadowDatabaseWithShadowSchema;
    private Map<String, ShadowDataSourceConfig> shadowConfigMap;

    public ShadowDataSourceConfig getShadowConfig(String url, String username) {
        return getShadowConfig(DatabaseUtil.getKey(url, username));
    }

    public ShadowDataSourceConfig getShadowConfig(String key) {
        if (shadowConfigMap == null) {
            return null;
        }
        ShadowDataSourceConfig shadowDataSourceConfig = shadowConfigMap.get(key);
        if (shadowDataSourceConfig != null) {
            if (shadowDataSourceConfig.isShadowDatabaseWithShadowTable() == null) {
                shadowDataSourceConfig.setShadowDatabaseWithShadowTable(isShadowDatabaseWithShadowTable());
            }
            if (shadowDataSourceConfig.isShadowDatabaseWithShadowSchema() == null) {
                shadowDataSourceConfig.setShadowDatabaseWithShadowSchema(isShadowDatabaseWithShadowSchema());
            }
        }
        return shadowDataSourceConfig;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isShadowDatabaseWithShadowTable() {
        return shadowDatabaseWithShadowTable;
    }

    public void setShadowDatabaseWithShadowTable(boolean shadowDatabaseWithShadowTable) {
        this.shadowDatabaseWithShadowTable = shadowDatabaseWithShadowTable;
    }

    public boolean isShadowDatabaseWithShadowSchema() {
        return shadowDatabaseWithShadowSchema;
    }

    public void setShadowDatabaseWithShadowSchema(boolean shadowDatabaseWithShadowSchema) {
        this.shadowDatabaseWithShadowSchema = shadowDatabaseWithShadowSchema;
    }

    public Map<String, ShadowDataSourceConfig> getShadowConfigMap() {
        return shadowConfigMap;
    }

    public void setShadowConfigMap(Map<String, ShadowDataSourceConfig> shadowConfigMap) {
        this.shadowConfigMap = shadowConfigMap;
    }
}
