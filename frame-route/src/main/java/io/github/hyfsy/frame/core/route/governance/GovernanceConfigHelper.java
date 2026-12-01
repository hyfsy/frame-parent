
package io.github.hyfsy.frame.core.route.governance;

import java.util.*;

import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.zone.AvailabilityZoneConfig;
import io.github.hyfsy.frame.core.route.shadow.baffle.BaffleConfigs;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import io.github.hyfsy.frame.core.route.mock.MockConfigs;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import io.github.hyfsy.frame.core.route.shadow.mq.ShadowMQConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.springframework.util.Assert;

/**
 * 方便操作配置对象
 */
public class GovernanceConfigHelper {

    public static final Comparator<SwimmingLane> SWIMMING_LANE_COMPARATOR =
        Comparator.comparingInt(SwimmingLane::getPriority).reversed();

    public static List<SwimmingLane> getOrderedSwimmingLanes(SwimmingLaneConfig swimmingLaneConfig) {
        List<SwimmingLane> swimmingLanes = getSwimmingLanes(swimmingLaneConfig);
        swimmingLanes.sort(SWIMMING_LANE_COMPARATOR);
        return swimmingLanes;
    }

    public static List<SwimmingLane> getSwimmingLanes(SwimmingLaneConfig swimmingLaneConfig) {
        if (swimmingLaneConfig == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(swimmingLaneConfig.getSwimmingLaneMap().values());
    }

    // ======================================================================================================

    public static MockConfigs getMockConfigs(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getMockConfigs();
    }

    public static BaffleConfigs getBaffleConfigs(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getBaffleConfigs();
    }

    public static ShadowRedisConfigs getShadowRedisConfigs(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getShadowRedisConfigs();
    }

    public static ShadowMQConfigs getShadowMQConfigs(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getShadowMQConfigs();
    }

    public static ShadowJobConfigs getShadowJobConfigs(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getShadowJobConfigs();
    }

    public static ShadowDataSourceConfigs getShadowDataSourceConfig(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
                getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getShadowDataSourceConfigs();
    }

    public static void addLosslessConfig(GovernanceConfig governanceConfig, String serviceName,
        LosslessConfig losslessConfig) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceName, "serviceName is null");
        Assert.notNull(losslessConfig, "losslessConfig is null");
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, true);
        serviceGovernanceConfig.setLosslessConfig(losslessConfig);
    }

    public static LosslessConfig getLosslessConfig(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getLosslessConfig();
    }

    public static void addAvailabilityZoneConfig(GovernanceConfig governanceConfig, String serviceName,
        AvailabilityZoneConfig availabilityZoneConfig) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceName, "serviceName is null");
        Assert.notNull(availabilityZoneConfig, "availabilityZoneConfig is null");
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, true);
        serviceGovernanceConfig.setAvailabilityZoneConfig(availabilityZoneConfig);
    }

    public static AvailabilityZoneConfig getAvailabilityZoneConfig(GovernanceConfig governanceConfig,
        String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getAvailabilityZoneConfig();
    }

    public static void addMessageGrayConfig(GovernanceConfig governanceConfig, String serviceName,
        MessageGrayConfig messageGrayConfig) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceName, "serviceName is null");
        Assert.notNull(messageGrayConfig, "messageGrayConfig is null");
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, true);
        serviceGovernanceConfig.setMessageGrayConfig(messageGrayConfig);
    }

    public static MessageGrayConfig getMessageGrayConfig(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, false);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        return serviceGovernanceConfig.getMessageGrayConfig();
    }

    public static void addSwimmingLane(GovernanceConfig governanceConfig, String serviceName,
        SwimmingLane swimmingLane) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceName, "serviceName is null");
        Assert.notNull(swimmingLane, "swimmingLane is null");
        SwimmingLaneConfig swimmingLaneConfig = getSwimmingLaneConfig(governanceConfig, serviceName, true);
        swimmingLaneConfig.getSwimmingLaneMap().put(swimmingLane.getTag(), swimmingLane);
    }

    public static SwimmingLane getSwimmingLane(GovernanceConfig governanceConfig, String serviceName, String tag) {
        if (governanceConfig == null || serviceName == null || tag == null) {
            return null;
        }
        SwimmingLaneConfig swimmingLaneConfig = getSwimmingLaneConfig(governanceConfig, serviceName, false);
        if (swimmingLaneConfig == null) {
            return null;
        }
        return swimmingLaneConfig.getSwimmingLaneByTag(tag);
    }

    public static void addSwimmingLaneConfig(GovernanceConfig governanceConfig, String serviceName,
        SwimmingLaneConfig swimmingLaneConfig) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceName, "serviceName is null");
        Assert.notNull(swimmingLaneConfig, "swimmingLaneConfig is null");
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, true);
        serviceGovernanceConfig.setSwimmingLaneConfig(swimmingLaneConfig);
    }

    public static SwimmingLaneConfig getSwimmingLaneConfig(GovernanceConfig governanceConfig, String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        return getSwimmingLaneConfig(governanceConfig, serviceName, false);
    }

    private static SwimmingLaneConfig getSwimmingLaneConfig(GovernanceConfig governanceConfig, String serviceName,
        boolean withDefault) {
        ServiceGovernanceConfig serviceGovernanceConfig =
            getServiceGovernanceConfig(governanceConfig, serviceName, withDefault);
        if (serviceGovernanceConfig == null) {
            return null;
        }
        SwimmingLaneConfig swimmingLaneConfig = serviceGovernanceConfig.getSwimmingLaneConfig();
        if (swimmingLaneConfig == null) {
            if (!withDefault) {
                return null;
            }
            swimmingLaneConfig = new SwimmingLaneConfig();
            serviceGovernanceConfig.setSwimmingLaneConfig(swimmingLaneConfig);
        }
        return swimmingLaneConfig;
    }

    public static void addServiceGovernanceConfig(GovernanceConfig governanceConfig,
        ServiceGovernanceConfig serviceGovernanceConfig) {
        Assert.notNull(governanceConfig, "governanceConfig is null");
        Assert.notNull(serviceGovernanceConfig, "serviceGovernanceConfig is null");
        Map<String, ServiceGovernanceConfig> serviceGovernanceConfigs =
            getServiceGovernanceConfigs(governanceConfig, true);
        serviceGovernanceConfigs.put(serviceGovernanceConfig.getServiceName(), serviceGovernanceConfig);
    }

    public static ServiceGovernanceConfig getServiceGovernanceConfig(GovernanceConfig governanceConfig,
        String serviceName) {
        if (governanceConfig == null || serviceName == null) {
            return null;
        }
        return getServiceGovernanceConfig(governanceConfig, serviceName, false);
    }

    private static ServiceGovernanceConfig getServiceGovernanceConfig(GovernanceConfig governanceConfig,
        String serviceName, boolean withDefault) {
        Map<String, ServiceGovernanceConfig> serviceGovernanceConfigs =
            getServiceGovernanceConfigs(governanceConfig, withDefault);
        if (serviceGovernanceConfigs == null) {
            return null;
        }
        ServiceGovernanceConfig serviceGovernanceConfig = serviceGovernanceConfigs.get(serviceName);
        if (serviceGovernanceConfig == null) {
            if (!withDefault) {
                return null;
            }
            serviceGovernanceConfig = new ServiceGovernanceConfig();
            serviceGovernanceConfig.setServiceName(serviceName);
            serviceGovernanceConfigs.put(serviceName, serviceGovernanceConfig);
        }
        return serviceGovernanceConfig;
    }

    public static Map<String, ServiceGovernanceConfig> getServiceGovernanceConfigs(GovernanceConfig governanceConfig) {
        if (governanceConfig == null) {
            return null;
        }
        return getServiceGovernanceConfigs(governanceConfig, false);
    }

    private static Map<String, ServiceGovernanceConfig> getServiceGovernanceConfigs(GovernanceConfig governanceConfig,
        boolean withDefault) {
        Map<String, ServiceGovernanceConfig> serviceGovernanceConfigs = governanceConfig.getServiceGovernanceConfigs();
        if (serviceGovernanceConfigs == null) {
            if (!withDefault) {
                return null;
            }
            serviceGovernanceConfigs = new HashMap<>();
            governanceConfig.setServiceGovernanceConfigs(serviceGovernanceConfigs);
        }
        return serviceGovernanceConfigs;
    }

    public static GovernanceConfig createGovernanceConfig() {
        return new GovernanceConfig();
    }
}
