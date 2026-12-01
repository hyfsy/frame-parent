package io.github.hyfsy.frame.core.route.shadow.cache.redis;

import java.util.*;

public class ShadowRedisConfigs {

    private boolean enabled;

    /**
     * 默认使用影子表
     */
    private boolean shadowRedisServer = false;

    /**
     * redis数据最大过期时间(h)
     */
    private double maxExpireTime = -1f;

    // TODO
    private Set<String> whiteList;

    // host:port:db -> config
    private Map<String, ShadowRedisConfig> shadowRedisConfigs;

    public static String getKey(String host, Integer port, Integer database) {
        String key =  host + ":" + port;
        if (database != null) {
            key += ":" + database;
        }
        return key;
    }

    public static String getKey(String host, Integer port) {
        return host + ":" + port;
    }

    public static List<RedisNodeInfo> toNodes(String nodes) {
        List<RedisNodeInfo> redisNodeInfos = new ArrayList<>();
        String[] split = nodes.split(",");
        for (String s : split) {
            String[] split1 = s.split(":");
            RedisNodeInfo redisNodeInfo = new RedisNodeInfo();
            redisNodeInfo.setHost(split1[0]);
            redisNodeInfo.setPort(Integer.parseInt(split1[1]));
            redisNodeInfos.add(redisNodeInfo);
        }
        return redisNodeInfos;
    }

    public static List<RedisNodeInfo> toNodes(ShadowRedisConfig shadowRedisConfig) {
        if (shadowRedisConfig == null || !shadowRedisConfig.isEnabled()) {
            return new ArrayList<>();
        }
        List<RedisNodeInfo> redisNodeInfos = new ArrayList<>();
        String nodes = shadowRedisConfig.getNodes();
        String[] split = nodes.split(",");
        for (String s : split) {
            String[] split1 = s.split(":");
            RedisNodeInfo redisNodeInfo = new RedisNodeInfo();
            redisNodeInfo.setHost(split1[0]);
            redisNodeInfo.setPort(Integer.parseInt(split1[1]));
            redisNodeInfo.setPassword(shadowRedisConfig.getShadowPassword());
            redisNodeInfo.setMaster(shadowRedisConfig.getMaster());
            String database = shadowRedisConfig.getDatabase();
            if (database != null && !database.isEmpty()) {
                redisNodeInfo.setDatabase(Integer.parseInt(database));
            }
            redisNodeInfos.add(redisNodeInfo);
        }
        return redisNodeInfos;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isShadowRedisServer() {
        return shadowRedisServer;
    }

    public void setShadowRedisServer(boolean shadowRedisServer) {
        this.shadowRedisServer = shadowRedisServer;
    }

    public double getMaxExpireTime() {
        return maxExpireTime;
    }

    public void setMaxExpireTime(double maxExpireTime) {
        this.maxExpireTime = maxExpireTime;
    }

    public Set<String> getWhiteList() {
        if (this.whiteList == null) {
            this.whiteList = new HashSet<>();
        }
        return whiteList;
    }

    public void setWhiteList(Set<String> whiteList) {
        this.whiteList = whiteList;
    }

    public ShadowRedisConfig getShadowRedisConfig(String key) {
        if (shadowRedisConfigs == null) {
            return null;
        }
        return this.shadowRedisConfigs.get(key);
    }

    public Map<String, ShadowRedisConfig> getShadowRedisConfigs() {
        return shadowRedisConfigs;
    }

    public void setShadowRedisConfigs(Map<String, ShadowRedisConfig> shadowRedisConfigs) {
        this.shadowRedisConfigs = shadowRedisConfigs;
    }
}
