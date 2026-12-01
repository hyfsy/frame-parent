package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import io.github.hyfsy.frame.core.route.governance.config.ConfigListener;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.*;

import javax.annotation.Nullable;
import java.util.Map;

public class NacosGovernanceRepository extends MemoryGovernanceRepository {

    private final ConfigListener configListener;

    // TODO
    private String configId = "governance-v2.json";

    public NacosGovernanceRepository(ConfigListener configListener) {
        this.configListener = configListener;
        configListener.subscribe(configId, new ConfigListener.ConfigCallback() {
            @Override
            public void onConfigChanged(@Nullable String config) {
                updateConfig(config);
            }
        });
        String config = configListener.getConfig(configId);
        updateConfig(config);
    }

    private void updateConfig(String config) {
        config = config == null ? "{}" : config;
        Map<String, RegionV> regions = JSON.parseObject(config, new TypeReference<Map<String, RegionV>>() {
        });
        setRegions(regions);
    }

    private void publishConfig() {
        int retryTime = 10;
        while (retryTime-- > 0) {
            boolean success = configListener.publish(configId, JSON.toJSONString(getRegions(), SerializerFeature.PrettyFormat));
            if (success) {
                break;
            }
        }
    }

    @Override
    public Region createRegion(String regionId) {
        Region region = super.createRegion(regionId);
        publishConfig();
        return region;
    }

    @Override
    public void deleteRegion(String regionId) {
        super.deleteRegion(regionId);
        publishConfig();
    }

    @Override
    public Namespace createOrUpdateNamespace(String regionId, Namespace namespace) {
        Namespace ns = super.createOrUpdateNamespace(regionId, namespace);
        publishConfig();
        return ns;
    }

    @Override
    public void deleteNamespace(String regionId, String namespaceId) {
        super.deleteNamespace(regionId, namespaceId);
        publishConfig();
    }

    @Override
    public Application createOrUpdateApplication(String regionId, String namespaceId, Application application) {
        Application app = super.createOrUpdateApplication(regionId, namespaceId, application);
        publishConfig();
        return app;
    }

    @Override
    public void deleteApplication(String regionId, String namespaceId, String appId) {
        super.deleteApplication(regionId, namespaceId, appId);
        publishConfig();
    }

    @Override
    public SwimmingLaneGroup createOrUpdateSwimmingLaneGroup(String regionId, String namespaceId, SwimmingLaneGroup swimmingLaneGroup) {
        SwimmingLaneGroup slg = super.createOrUpdateSwimmingLaneGroup(regionId, namespaceId, swimmingLaneGroup);
        publishConfig();
        return slg;
    }

    @Override
    public void deleteSwimmingLaneGroup(String regionId, String namespaceId, Long groupId, String name) {
        super.deleteSwimmingLaneGroup(regionId, namespaceId, groupId, name);
        publishConfig();
    }

    @Override
    public SwimmingLane createOrUpdateSwimmingLane(String regionId, String namespaceId, SwimmingLane swimmingLane) {
        SwimmingLane sl = super.createOrUpdateSwimmingLane(regionId, namespaceId, swimmingLane);
        publishConfig();
        return sl;
    }

    @Override
    public void deleteSwimmingLane(String regionId, String namespaceId, Long laneId) {
        super.deleteSwimmingLane(regionId, namespaceId, laneId);
        publishConfig();
    }

    @Override
    public TagPolicy createOrUpdateTagPolicy(String regionId, String namespaceId, TagPolicy tagPolicy) {
        TagPolicy tp = super.createOrUpdateTagPolicy(regionId, namespaceId, tagPolicy);
        publishConfig();
        return tp;
    }

    // public static class Config extends LinkedHashMap<String, Config.R> {
    //     public static class R {
    //         private String id;
    //         private Ns namespace;
    //     }
    //     public static class Ns {
    //         private String id;
    //         private String name;
    //         private String describe;
    //         private List<T> tags;
    //         private List<A> applications;
    //         private List<SLG> swimmingLaneGroups;
    //     }
    //     public static class T {
    //         private String key;
    //         private String value;
    //     }
    //     public static class A {
    //         private String id;
    //         private String name;
    //         private String source;
    //         private Boolean sentinelEnable;
    //         private Boolean switchEnable;
    //         private List<T> tags;
    //         private String extraInfo;
    //     }
    //     public static class SLG {
    //         private Long id;
    //         private String name;
    //         private Integer status;
    //         private String entryAppId;
    //         private String appIds;
    //         private Boolean messageQueueGrayEnable;
    //         private String messageQueueFilterSide;
    //         private Boolean recordCanaryDetail;
    //         private Integer canaryModel;
    //         private List<SL> swimmingLanes;
    //     }
    //     public static class SL {
    //         private Long id;
    //         private String name;
    //         private String tag;
    //         private Boolean enable;
    //         private Boolean enableRules;
    //         private List<ER> entryRules;
    //     }
    //     public static class ER {
    //
    //     }
    // }
}
