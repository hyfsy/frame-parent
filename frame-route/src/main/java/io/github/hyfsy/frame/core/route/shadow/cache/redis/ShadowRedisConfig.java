
package io.github.hyfsy.frame.core.route.shadow.cache.redis;

/**
 * https://www.php.cn/faq/553752.html
 * <p>
 * 单节点：配置单nodes
 * <p>
 * 主从（复制）：配置和单节点一样，只是服务器的从节点要执行slaveof/replicaof(高版本)
 * <p>
 * 哨兵：配置master和多nodes(哨兵)，具体节点信息从哨兵获取，master用于区分不同的哨兵集群，一般配置为ip:port，查找从服务器使用上面的主从复制里的从服务器
 * <p>
 * 集群：配置多nodes
 */
public class ShadowRedisConfig {

    private boolean enabled = true;

    private String master; // sentinel ip:port
    private String nodes; // single,sentinel,cluster ip:port,ip:port
    private String database; // single,sentinel,cluster
    private String shadowPassword; // single,sentinel,cluster

    private String mode; // single,sentinel,cluster master参数处理，防错，一般不用配置
    private String type; // jedis,lettuce,redisson check

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getMaster() {
        return master;
    }

    public void setMaster(String master) {
        this.master = master;
    }

    public String getNodes() {
        return nodes;
    }

    public void setNodes(String nodes) {
        this.nodes = nodes;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getShadowPassword() {
        return shadowPassword;
    }

    public void setShadowPassword(String shadowPassword) {
        this.shadowPassword = shadowPassword;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
