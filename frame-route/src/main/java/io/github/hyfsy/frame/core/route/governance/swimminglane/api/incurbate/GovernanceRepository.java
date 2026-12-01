
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.*;
import org.springframework.lang.Nullable;

import java.util.List;

public interface GovernanceRepository {

    Region createRegion(String regionId);

    void deleteRegion(String regionId);

    List<Region> listRegions();

    Namespace createOrUpdateNamespace(String regionId, Namespace namespace);

    void deleteNamespace(String regionId, String namespaceId);

    List<Namespace> listNamespaces(String regionId, @Nullable String name, @Nullable List<Tag> tags);

    Namespace queryNamespace(String regionId, String namespaceId);

    Application createOrUpdateApplication(String regionId, String namespaceId, Application application);

    void deleteApplication(String regionId, @Nullable String namespaceId, String appId);

    List<Application> listApplication(String regionId, @Nullable String namespaceId, @Nullable String appName,
        @Nullable String appId, @Nullable Boolean sentinelEnable, @Nullable Boolean switchEnable,
        @Nullable List<Tag> tags);

    List<ApplicationInstance> listApplicationInstance(String regionId, @Nullable String namespaceId,
        @Nullable String appName, @Nullable List<Tag> tags);

    SwimmingLaneGroup createOrUpdateSwimmingLaneGroup(String regionId, String namespaceId,
        SwimmingLaneGroup swimmingLaneGroup);

    void deleteSwimmingLaneGroup(String regionId, @Nullable String namespaceId, @Nullable Long groupId,
        @Nullable String name);

    List<SwimmingLaneGroup> listSwimmingLaneGroups(String regionId, @Nullable String namespaceId);

    SwimmingLane createOrUpdateSwimmingLane(String regionId, String namespaceId, SwimmingLane swimmingLane);

    void deleteSwimmingLane(String regionId, @Nullable String namespaceId, Long laneId);

    List<SwimmingLane> listSwimmingLanes(String regionId, @Nullable String namespaceId, Long groupId);

    SwimmingLane querySwimmingLane(String regionId, @Nullable String namespaceId, Long laneId);

    // ==========================================

    List<String> getTagsBySwimmingLaneGroupId(String regionId, @Nullable String namespaceId, Long groupId);

    List<Application> listApplicationBySwimmingLaneGroupTags(String regionId, String namespaceId, Long groupId,
        @Nullable List<Tag> tags);

    // ==========================================

    TagPolicy createOrUpdateTagPolicy(String regionId, String namespaceId, TagPolicy tagPolicy);

    List<TagPolicy> listTagPolicies(String regionId, @Nullable String namespaceId, /* @Nullable */ String source, String appName);
}
