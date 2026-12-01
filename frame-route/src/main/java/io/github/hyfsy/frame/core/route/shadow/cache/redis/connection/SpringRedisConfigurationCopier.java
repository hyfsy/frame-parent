package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy.NodeMatchStrategy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy.NodesMatchStrategy;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.ShadowNamedNode;
import org.springframework.data.redis.connection.*;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class SpringRedisConfigurationCopier {

    private final ShadowRedisConfigs shadowRedisConfigs;

    public SpringRedisConfigurationCopier(ShadowRedisConfigs shadowRedisConfigs) {
        this.shadowRedisConfigs = shadowRedisConfigs;
    }

    public RedisClusterConfiguration copyRedisClusterConfiguration(RedisClusterConfiguration redisClusterConfiguration) {
        RedisClusterConfiguration shadowRedisClusterConfiguration = new RedisClusterConfiguration();

        Set<RedisNode> clusters = redisClusterConfiguration.getClusterNodes();
        Integer maxRedirects = redisClusterConfiguration.getMaxRedirects();
        RedisPassword password = redisClusterConfiguration.getPassword();

        NodesMatchStrategy nodesMatchStrategy = new NodesMatchStrategy();
        List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(clusters.stream().map(n -> toAddress(n.getHost(), n.getPort())).collect(Collectors.joining(",")));
        ShadowRedisConfig shadowRedisConfig = nodesMatchStrategy.match(shadowRedisConfigs, nodes);

        if (shadowRedisConfig != null) {
            List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig);

            if (!shadowNodes.isEmpty()) {
                Set<RedisNode> shadowClusters = new LinkedHashSet<>();

                for (RedisNodeInfo node : shadowNodes) {
                    RedisNode.RedisNodeBuilder builder = RedisNode.newRedisNode();
                    // builder.withId();
                    // builder.withName();
                    builder.listeningAt(node.getHost(), node.getPort());
                    // builder.promotedAs();
                    // if (node.getMaster() != null) {
                    //     builder.slaveOf(node.getMaster());
                    // }
                    RedisNode redisNode = builder.build();
                    shadowClusters.add(redisNode);
                }

                clusters = shadowClusters;
            }

            password = RedisPassword.of(shadowRedisConfig.getShadowPassword());

        }




        shadowRedisClusterConfiguration.setClusterNodes(clusters);
        shadowRedisClusterConfiguration.setMaxRedirects(maxRedirects);
        shadowRedisClusterConfiguration.setPassword(password);

        return shadowRedisClusterConfiguration;
    }

    public RedisSentinelConfiguration copyRedisSentinelConfiguration(RedisSentinelConfiguration redisSentinelConfiguration) {
        RedisSentinelConfiguration shadowRedisSentinelConfiguration = new RedisSentinelConfiguration();
        NamedNode master = redisSentinelConfiguration.getMaster();
        Set<RedisNode> sentinels = redisSentinelConfiguration.getSentinels();
        int database = redisSentinelConfiguration.getDatabase();
        RedisPassword password = redisSentinelConfiguration.getPassword();

        List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(sentinels.stream().map(n -> toAddress(n.getHost(), n.getPort())).collect(Collectors.joining(",")));
        NodesMatchStrategy nodesMatchStrategy = new NodesMatchStrategy();
        ShadowRedisConfig shadowRedisConfig = nodesMatchStrategy.match(shadowRedisConfigs, nodes);
        if (shadowRedisConfig != null) {
            List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig);

            if (master != null) {
                master = new ShadowNamedNode(master);
            }

            if (!shadowNodes.isEmpty()) {
                Set<RedisNode> shadowSentinels = new LinkedHashSet<>();

                for (RedisNodeInfo node : shadowNodes) {
                    RedisNode.RedisNodeBuilder builder = RedisNode.newRedisNode();
                    // builder.withId();
                    // builder.withName();
                    builder.listeningAt(node.getHost(), node.getPort());
                    // builder.promotedAs();
                    // 有配置master，这边就不需要了
                    // if (node.getMaster() != null) {
                    //     builder.slaveOf(node.getMaster());
                    // }
                    RedisNode redisNode = builder.build();
                    shadowSentinels.add(redisNode);
                }

                sentinels = shadowSentinels;
            }

            database = shadowRedisConfig.getDatabase() == null ? database : Integer.parseInt(shadowRedisConfig.getDatabase());
            password = RedisPassword.of(shadowRedisConfig.getShadowPassword());

        }

        shadowRedisSentinelConfiguration.setMaster(master);
        shadowRedisSentinelConfiguration.setSentinels(sentinels);
        shadowRedisSentinelConfiguration.setDatabase(database);
        shadowRedisSentinelConfiguration.setPassword(password);

        return shadowRedisSentinelConfiguration;
    }

    public RedisStandaloneConfiguration copyRedisStandaloneConfiguration(RedisStandaloneConfiguration redisStandaloneConfiguration) {
        RedisStandaloneConfiguration shadowRedisStandaloneConfiguration = new RedisStandaloneConfiguration();
        String hostName = redisStandaloneConfiguration.getHostName();
        int port = redisStandaloneConfiguration.getPort();
        int database = redisStandaloneConfiguration.getDatabase();
        RedisPassword password = redisStandaloneConfiguration.getPassword();

        NodeMatchStrategy nodeMatchStrategy = new NodeMatchStrategy(database);

        List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(toAddress(hostName, port));
        ShadowRedisConfig shadowRedisConfig = nodeMatchStrategy.match(shadowRedisConfigs, nodes);

        if (shadowRedisConfig != null) {
            List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig);
            if (!shadowNodes.isEmpty()) {
                RedisNodeInfo redisNodeInfo = shadowNodes.get(0);
                hostName = redisNodeInfo.getHost();
                port = redisNodeInfo.getPort();
            }
            database = shadowRedisConfig.getDatabase() == null ? database : Integer.parseInt(shadowRedisConfig.getDatabase());
            password = RedisPassword.of(shadowRedisConfig.getShadowPassword());
        }

        shadowRedisStandaloneConfiguration.setHostName(hostName);
        shadowRedisStandaloneConfiguration.setPort(port);
        shadowRedisStandaloneConfiguration.setDatabase(database);
        shadowRedisStandaloneConfiguration.setPassword(password);
        return shadowRedisStandaloneConfiguration;
    }

    public RedisSocketConfiguration copyRedisSocketConfiguration(RedisSocketConfiguration redisSocketConfiguration) {
        RedisSocketConfiguration shadowRedisSocketConfiguration = new RedisSocketConfiguration();
        String socket = redisSocketConfiguration.getSocket();
        int pathIdx = socket.lastIndexOf(File.separator);
        String socketName = socket.substring(pathIdx + 1);
        socketName = (String) RedisShadowTable.shadow(socketName);
        socket = socket.substring(0, pathIdx) + File.separator + socketName;
        shadowRedisSocketConfiguration.setSocket(socket);
        shadowRedisSocketConfiguration.setDatabase(redisSocketConfiguration.getDatabase());
        shadowRedisSocketConfiguration.setPassword(redisSocketConfiguration.getPassword());
        return shadowRedisSocketConfiguration;
    }

    public RedisStaticMasterReplicaConfiguration copyRedisStaticMasterReplicaConfiguration(RedisStaticMasterReplicaConfiguration redisStaticMasterReplicaConfiguration) {
        RedisStaticMasterReplicaConfiguration shadowRedisStaticMasterReplicaConfiguration = new RedisStaticMasterReplicaConfiguration("localhost", 6379);

        // 清空无用节点
        ((List<RedisStandaloneConfiguration>) Reflect.on(shadowRedisStaticMasterReplicaConfiguration).get("nodes")).clear();

        List<RedisStandaloneConfiguration> nodes = redisStaticMasterReplicaConfiguration.getNodes();
        int database = redisStaticMasterReplicaConfiguration.getDatabase();
        RedisPassword password = redisStaticMasterReplicaConfiguration.getPassword();

        NodesMatchStrategy nodesMatchStrategy = new NodesMatchStrategy();
        String nodesString = nodes.stream().map(n -> toAddress(n.getHostName(), n.getPort())).collect(Collectors.joining(","));
        ShadowRedisConfig shadowRedisConfig = nodesMatchStrategy.match(shadowRedisConfigs, ShadowRedisConfigs.toNodes(nodesString));
        if (shadowRedisConfig != null) {
            List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
            nodes = shadowNodes.stream().map(n -> {
                RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration();
                redisStandaloneConfiguration.setHostName(n.getHost());
                redisStandaloneConfiguration.setPort(n.getPort());
                redisStandaloneConfiguration.setDatabase(n.getDatabase());
                redisStandaloneConfiguration.setPassword(n.getPassword());
                return redisStandaloneConfiguration;
            }).collect(Collectors.toList());

            if (shadowRedisConfig.getShadowPassword() != null) {
                password = RedisPassword.of(shadowRedisConfig.getShadowPassword());
            }
            if (shadowRedisConfig.getDatabase() != null) {
                database = Integer.parseInt(shadowRedisConfig.getDatabase());
            }
        }

        // database和password先处理
        shadowRedisStaticMasterReplicaConfiguration.setDatabase(database);
        shadowRedisStaticMasterReplicaConfiguration.setPassword(password);

        for (RedisStandaloneConfiguration node : nodes) {
            shadowRedisStaticMasterReplicaConfiguration.addNode(node.getHostName(), node.getPort());
        }

        return shadowRedisStaticMasterReplicaConfiguration;
    }

    private String toAddress(String host, int port) {
        return host + ":" + port;
    }
}
