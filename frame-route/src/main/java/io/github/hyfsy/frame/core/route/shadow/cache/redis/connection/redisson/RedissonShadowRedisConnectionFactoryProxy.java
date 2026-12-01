package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.redisson;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy.NodeMatchStrategy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy.NodesMatchStrategy;
import io.github.hyfsy.frame.core.route.spring.ProxyUtils;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.AbstractShadowReactiveRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
// import org.redisson.api.NatMapper;
import org.redisson.api.RedissonClient;
import org.redisson.config.*;
import org.redisson.connection.ConnectionManager;
import org.redisson.spring.data.connection.RedissonConnectionFactory;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

import java.util.*;
import java.util.stream.Collectors;

public class RedissonShadowRedisConnectionFactoryProxy extends AbstractShadowReactiveRedisConnectionFactoryProxy<RedissonConnectionFactory> {

    private static final String ADDRESS_PREFIX = "redis://";

    public RedissonShadowRedisConnectionFactoryProxy(RedissonConnectionFactory redisConnectionFactory, ShadowRedisConfigs shadowRedisConfigs) {
        super(redisConnectionFactory, shadowRedisConfigs);
    }

    @Override
    protected RedissonConnectionFactory createShadowRedisConnectionFactory(RedissonConnectionFactory redissonConnectionFactory) {

        // 处理代理对象无法反射的问题
        redissonConnectionFactory = ProxyUtils.getOriginTarget(redissonConnectionFactory);

        RedissonClient redissonClient = Reflect.on(redissonConnectionFactory).get("redisson");

        Config shadowConfig = copyConfig(redissonClient.getConfig());

        RedissonConnectionFactory shadowRedissonConnectionFactory = new RedissonConnectionFactory(shadowConfig);

        try {
            shadowRedissonConnectionFactory.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return shadowRedissonConnectionFactory;
    }

    private Config copyConfig(Config config) {
        Config shadowConfig = new Config();

        Reflect reflect = Reflect.on(config);
        SentinelServersConfig sentinelServersConfig = reflect.get("sentinelServersConfig");
        MasterSlaveServersConfig masterSlaveServersConfig = reflect.get("masterSlaveServersConfig");
        SingleServerConfig singleServerConfig = reflect.get("singleServerConfig");
        ClusterServersConfig clusterServersConfig = reflect.get("clusterServersConfig");
        ReplicatedServersConfig replicatedServersConfig = reflect.get("replicatedServersConfig");
        ConnectionManager connectionManager = reflect.get("masterSlaveServersConfig");

        if (sentinelServersConfig != null) {

            List<String> sentinelAddresses = sentinelServersConfig.getSentinelAddresses();
            // NatMapper natMapper = sentinelServersConfig.getNatMapper();
            String masterName = sentinelServersConfig.getMasterName();
            int database = sentinelServersConfig.getDatabase();

            ShadowRedisConfig shadowRedisConfig = matchNodesConfig(sentinelAddresses);
            if (shadowRedisConfig != null) {
                List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
                if (!shadowNodes.isEmpty()) {
                    sentinelAddresses = shadowNodes.stream().map(this::toAddress).collect(Collectors.toList());
                }
                // if (natMapper != null) {
                //     natMapper = new ShadowNatMapper(natMapper);
                // }
                if (shadowRedisConfig.getMaster() != null) {
                    masterName = (String) RedisShadowTable.shadow(shadowRedisConfig.getMaster());
                }
                if (shadowRedisConfig.getDatabase() != null) {
                    database = Integer.parseInt(shadowRedisConfig.getDatabase());
                }
            }

            SentinelServersConfig shadowSentinelServersConfig = shadowConfig.useSentinelServers()
                    .addSentinelAddress(sentinelAddresses.toArray(new String[0]))
                    // .setNatMapper(natMapper)
                    .setMasterName(masterName)
                    .setDatabase(database)
                    .setScanInterval(sentinelServersConfig.getScanInterval())
                    ;
            if (Reflect.on(sentinelServersConfig).existField("checkSentinelsList")) {
                Reflect.on(sentinelServersConfig).copyTo(shadowSentinelServersConfig, "checkSentinelsList");
            }
            copyBaseMasterSlaveServersConfig(sentinelServersConfig, shadowSentinelServersConfig);
        }
        else if (masterSlaveServersConfig != null) {

            Set<String> slaveAddresses = masterSlaveServersConfig.getSlaveAddresses();
            String masterAddress = masterSlaveServersConfig.getMasterAddress();
            int database = masterSlaveServersConfig.getDatabase();

            Set<String> sentinelAddresses = new HashSet<>();
            sentinelAddresses.addAll(masterSlaveServersConfig.getSlaveAddresses());
            sentinelAddresses.add(masterSlaveServersConfig.getMasterAddress());
            ShadowRedisConfig shadowRedisConfig = matchNodesConfig(sentinelAddresses);
            if (shadowRedisConfig != null) {
                List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
                if (!shadowNodes.isEmpty()) {
                    slaveAddresses = shadowNodes.stream().map(this::toAddress).collect(Collectors.toSet());
                }
                if (shadowRedisConfig.getMaster() != null) {
                    RedisNodeInfo redisNodeInfo = ShadowRedisConfigs.toNodes(shadowRedisConfig.getMaster()).get(0);
                    masterAddress = toAddress(redisNodeInfo);
                }
                if (shadowRedisConfig.getDatabase() != null) {
                    database = Integer.parseInt(shadowRedisConfig.getDatabase());
                }
            }

            MasterSlaveServersConfig shadowMasterSlaveServersConfig = shadowConfig.useMasterSlaveServers()
                    .addSlaveAddress(slaveAddresses.toArray(new String[0]))
                    .setMasterAddress(masterAddress)
                    .setDatabase(database);
            copyBaseMasterSlaveServersConfig(masterSlaveServersConfig, shadowMasterSlaveServersConfig);
        }
        else if (singleServerConfig != null) {
            String address = singleServerConfig.getAddress();
            int database = singleServerConfig.getDatabase();

            ShadowRedisConfig shadowRedisConfig = matchNodeConfig(address, database);

            if (shadowRedisConfig != null) {
                List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
                if (!shadowNodes.isEmpty()) {
                    address = toAddress(shadowNodes.get(0));
                }
                if (shadowRedisConfig.getDatabase() != null) {
                    database = Integer.parseInt(shadowRedisConfig.getDatabase());
                }
            }

            SingleServerConfig shadowSingleServerConfig = shadowConfig.useSingleServer()
                    .setAddress(address)
                    .setSubscriptionConnectionMinimumIdleSize(singleServerConfig.getSubscriptionConnectionMinimumIdleSize())
                    .setSubscriptionConnectionPoolSize(singleServerConfig.getSubscriptionConnectionPoolSize())
                    .setConnectionMinimumIdleSize(singleServerConfig.getConnectionMinimumIdleSize())
                    .setConnectionPoolSize(singleServerConfig.getConnectionPoolSize())
                    .setDatabase(database)
                    .setDnsMonitoringInterval(singleServerConfig.getDnsMonitoringInterval());
            copyBaseConfig(singleServerConfig, shadowSingleServerConfig);
        }
        else if (clusterServersConfig != null) {

            // NatMapper natMapper = clusterServersConfig.getNatMapper();
            List<String> nodeAddresses = clusterServersConfig.getNodeAddresses();

            ShadowRedisConfig shadowRedisConfig = matchNodesConfig(nodeAddresses);

            if (shadowRedisConfig != null) {
                List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
                if (!shadowNodes.isEmpty()) {
                    nodeAddresses = shadowNodes.stream().map(this::toAddress).collect(Collectors.toList());
                }
                // if (natMapper != null) {
                //     natMapper = new ShadowNatMapper(natMapper);
                // }
            }

            ClusterServersConfig shaodwClusterServersConfig = shadowConfig.useClusterServers()
                    // .setNatMapper(natMapper)
                    .addNodeAddress(nodeAddresses.toArray(new String[0]))
                    .setScanInterval(clusterServersConfig.getScanInterval())
                    ;
            if (Reflect.on(clusterServersConfig).existField("checkSlotsCoverage")) {
                Reflect.on(clusterServersConfig).copyTo(shaodwClusterServersConfig, "checkSlotsCoverage");
            }
            copyBaseMasterSlaveServersConfig(clusterServersConfig, shaodwClusterServersConfig);
        }
        else if (replicatedServersConfig != null) {
            List<String> nodeAddresses = replicatedServersConfig.getNodeAddresses();
            int database = replicatedServersConfig.getDatabase();

            ShadowRedisConfig shadowRedisConfig = matchNodesConfig(nodeAddresses);
            if (shadowRedisConfig != null) {
                List<RedisNodeInfo> shadowNodes = ShadowRedisConfigs.toNodes(shadowRedisConfig.getNodes());
                if (!shadowNodes.isEmpty()) {
                    nodeAddresses = shadowNodes.stream().map(this::toAddress).collect(Collectors.toList());
                }
                if (shadowRedisConfig.getDatabase() != null) {
                    database = Integer.parseInt(shadowRedisConfig.getDatabase());
                }
            }

            ReplicatedServersConfig shadowReplicatedServersConfig = shadowConfig.useReplicatedServers()
                    .addNodeAddress(nodeAddresses.toArray(new String[0]))
                    .setScanInterval(replicatedServersConfig.getScanInterval())
                    .setDatabase(database)
                    ;
            copyBaseMasterSlaveServersConfig(replicatedServersConfig, shadowReplicatedServersConfig);
        }

        shadowConfig.useCustomServers(connectionManager);
        shadowConfig.setThreads(config.getThreads());
        shadowConfig.setNettyThreads(config.getNettyThreads());
        shadowConfig.setCodec(config.getCodec());
        shadowConfig.setExecutor(config.getExecutor());
        shadowConfig.setReferenceEnabled(config.isReferenceEnabled());
        shadowConfig.setTransportMode(config.getTransportMode());
        shadowConfig.setEventLoopGroup(config.getEventLoopGroup());
        shadowConfig.setLockWatchdogTimeout(config.getLockWatchdogTimeout());
        shadowConfig.setKeepPubSubOrder(config.isKeepPubSubOrder());
        shadowConfig.setDecodeInExecutor(config.isDecodeInExecutor());
        shadowConfig.setUseScriptCache(config.isUseScriptCache());
        shadowConfig.setMinCleanUpDelay(config.getMinCleanUpDelay());
        shadowConfig.setMaxCleanUpDelay(config.getMaxCleanUpDelay());
        if (reflect.existField("cleanUpKeysAmount")) {
            reflect.copyTo(shadowConfig, "cleanUpKeysAmount");
        }
        if (reflect.existField("nettyHook")) {
            reflect.copyTo(shadowConfig, "nettyHook");
        }
        if (reflect.existField("useThreadClassLoader")) {
            reflect.copyTo(shadowConfig, "useThreadClassLoader");
        }
        shadowConfig.setAddressResolverGroupFactory(config.getAddressResolverGroupFactory());

        return shadowConfig;
    }

    /**
     * 低版本BaseConfig为包级别访问
     */
    private void copyBaseConfig(Object config, Object shadowConfig) {

        Reflect reflect = Reflect.on(config);

        reflect.copyTo(shadowConfig, "idleConnectionTimeout");
        if (reflect.existField("pingTimeout")) {
            reflect.copyTo(shadowConfig, "pingTimeout");
        }
        reflect.copyTo(shadowConfig, "connectTimeout");
        reflect.copyTo(shadowConfig, "timeout");
        reflect.copyTo(shadowConfig, "retryAttempts");
        reflect.copyTo(shadowConfig, "retryInterval");
        reflect.copyTo(shadowConfig, "password");
        if (reflect.existField("username")) {
            reflect.copyTo(shadowConfig, "username");
        }
        reflect.copyTo(shadowConfig, "subscriptionsPerConnection");
        reflect.copyTo(shadowConfig, "clientName");
        reflect.copyTo(shadowConfig, "sslEnableEndpointIdentification");
        reflect.copyTo(shadowConfig, "sslProvider");
        reflect.copyTo(shadowConfig, "sslTruststore");
        reflect.copyTo(shadowConfig, "sslTruststorePassword");
        reflect.copyTo(shadowConfig, "sslKeystore");
        reflect.copyTo(shadowConfig, "sslKeystorePassword");
        reflect.copyTo(shadowConfig, "pingConnectionInterval");
        reflect.copyTo(shadowConfig, "keepAlive");
        reflect.copyTo(shadowConfig, "tcpNoDelay");
    }

    // private <T extends BaseConfig<T>> void copyBaseConfig(BaseConfig<T> config, BaseConfig<T> shadowConfig) {
    //     shadowConfig.setIdleConnectionTimeout(config.getIdleConnectionTimeout())
    //             .setConnectTimeout(config.getConnectTimeout())
    //             .setTimeout(config.getTimeout())
    //             .setRetryAttempts(config.getRetryAttempts())
    //             .setRetryInterval(config.getRetryInterval())
    //             .setPassword(config.getPassword())
    //             .setUsername(config.getUsername())
    //             .setSubscriptionsPerConnection(config.getSubscriptionsPerConnection())
    //             .setClientName(config.getClientName())
    //             .setSslEnableEndpointIdentification(config.isSslEnableEndpointIdentification())
    //             .setSslProvider(config.getSslProvider())
    //             .setSslTruststore(config.getSslTruststore())
    //             .setSslTruststorePassword(config.getSslTruststorePassword())
    //             .setSslKeystore(config.getSslKeystore())
    //             .setSslKeystorePassword(config.getSslKeystorePassword())
    //             .setPingConnectionInterval(config.getPingConnectionInterval())
    //             .setKeepAlive(config.isKeepAlive())
    //             .setTcpNoDelay(config.isTcpNoDelay())
    //     ;
    // }

    private <T extends BaseMasterSlaveServersConfig<T>> void copyBaseMasterSlaveServersConfig(BaseMasterSlaveServersConfig<T> config, BaseMasterSlaveServersConfig<T> shadowConfig) {
        copyBaseConfig(config, shadowConfig);
        shadowConfig.setLoadBalancer(config.getLoadBalancer())
                .setSlaveConnectionMinimumIdleSize(config.getSlaveConnectionMinimumIdleSize())
                .setSlaveConnectionPoolSize(config.getSlaveConnectionPoolSize())
                .setFailedSlaveReconnectionInterval(config.getFailedSlaveReconnectionInterval())
                .setFailedSlaveCheckInterval(config.getFailedSlaveCheckInterval())
                .setMasterConnectionMinimumIdleSize(config.getMasterConnectionMinimumIdleSize())
                .setMasterConnectionPoolSize(config.getMasterConnectionPoolSize())
                .setReadMode(config.getReadMode())
                .setSubscriptionMode(config.getSubscriptionMode())
                .setSubscriptionConnectionMinimumIdleSize(config.getSubscriptionConnectionMinimumIdleSize())
                .setSubscriptionConnectionPoolSize(config.getSubscriptionConnectionPoolSize())
                .setDnsMonitoringInterval(config.getDnsMonitoringInterval())
                ;
    }

    private String removePrefix(String address) {
        return address.substring(ADDRESS_PREFIX.length());
    }

    private String toAddress(RedisNodeInfo redisNodeInfo) {
        return ADDRESS_PREFIX + redisNodeInfo.getHost() + ":" + redisNodeInfo.getPort();
    }

    private ShadowRedisConfig matchNodeConfig(String address, int database) {
        NodeMatchStrategy nodeMatchStrategy = new NodeMatchStrategy(database);
        List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(removePrefix(address));
        return nodeMatchStrategy.match(shadowRedisConfigs, nodes);
    }

    private ShadowRedisConfig matchNodesConfig(Collection<String> addresses) {
        NodesMatchStrategy nodesMatchStrategy = new NodesMatchStrategy();
        Set<String> sentinelAddresses = new HashSet<>(addresses);
        List<RedisNodeInfo> redisNodeInfos = sentinelAddresses.stream()
                .map(address -> ShadowRedisConfigs.toNodes(removePrefix(address)))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        return nodesMatchStrategy.match(shadowRedisConfigs, redisNodeInfos);
    }
}
