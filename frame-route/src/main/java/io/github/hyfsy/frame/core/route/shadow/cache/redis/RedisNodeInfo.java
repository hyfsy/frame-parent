package io.github.hyfsy.frame.core.route.shadow.cache.redis;

public class RedisNodeInfo {

    private String host;
    private Integer port;

    private String password;
    private String master;
    private Integer database;

    public String getKey() {
        return host + ":" + port;
    }

    public String getHost() {
        return host;
    }

    public RedisNodeInfo setHost(String host) {
        this.host = host;
        return this;
    }

    public Integer getPort() {
        return port;
    }

    public RedisNodeInfo setPort(Integer port) {
        this.port = port;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMaster() {
        return master;
    }

    public RedisNodeInfo setMaster(String master) {
        this.master = master;
        return this;
    }

    public Integer getDatabase() {
        return database;
    }

    public RedisNodeInfo setDatabase(Integer database) {
        this.database = database;
        return this;
    }
}
