
package io.github.hyfsy.frame.core.route.shadow.database;

public class DataSourceMetadata {

    private String key;
    private String type;
    private String url;
    private String userName;
    private String driverClassName;
    private String dbType;
    private ShadowDataSourceConfig shadowDataSourceConfig;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    public String getDbType() {
        return dbType;
    }

    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    public ShadowDataSourceConfig getShadowConfig() {
        return shadowDataSourceConfig;
    }

    public void setShadowConfig(ShadowDataSourceConfig shadowDataSourceConfig) {
        this.shadowDataSourceConfig = shadowDataSourceConfig;
    }
}
