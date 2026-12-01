package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.EntryRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class MemoryGovernanceRepository implements GovernanceRepository {

    private Map<String, RegionV> regions = new ConcurrentHashMap<>();

    @Override
    public Region createRegion(String regionId) {
        regions.computeIfAbsent(regionId, (k) -> {
            RegionV regionV = new RegionV();
            regionV.id = regionId;
            return regionV;
        });
        RegionV regionV = regions.get(regionId);
        return regionV.toRegion();
    }

    @Override
    public void deleteRegion(String regionId) {
        regions.remove(regionId);
    }

    @Override
    public List<Region> listRegions() {
        return regions.values().stream().map(RegionV::toRegion).collect(Collectors.toList());
    }

    private RegionV checkRegion(String regionId) {
        RegionV regionV = regions.get(regionId);
        if (regionV == null) {
            throw new RuntimeException("regionId not found: " + regionId);
        }
        return regionV;
    }

    private NamespaceV checkNamespace(String regionId, String namespaceId) {
        RegionV regionV = checkRegion(regionId);
        NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
        if (namespaceV == null) {
            throw new RuntimeException("namespace not found: " + namespaceId);
        }
        return namespaceV;
    }

    @Override
    public Namespace createOrUpdateNamespace(String regionId, Namespace namespace) {
        boolean create = namespace.getId() == null;
        if (create) {
            RegionV regionV = checkRegion(regionId);
            NamespaceV namespaceV = new NamespaceV();
            namespaceV.regionId = regionId;
            namespaceV.id = UUID.randomUUID().toString();
            namespaceV.name = namespace.getName();
            namespaceV.describe = namespace.getDescribe();
            namespaceV.tags = TagV.toTags(namespace.getTags());
            regionV.namespaces.putIfAbsent(namespaceV.name, namespaceV);
            NamespaceV newNamespaceV = regionV.namespaces.get(namespaceV.name);
            return newNamespaceV.toNamespace();
        }
        else {
            NamespaceV namespaceV = checkNamespace(regionId, namespace.getId());
            namespaceV.name = namespace.getName();
            namespaceV.describe = namespace.getDescribe();
            namespaceV.tags = TagV.toTags(namespace.getTags());
            return namespaceV.toNamespace();
        }
    }

    @Override
    public void deleteNamespace(String regionId, String namespaceId) {
        RegionV regionV = checkRegion(regionId);
        regionV.namespaces.remove(namespaceId);
    }

    @Override
    public List<Namespace> listNamespaces(String regionId, String name, List<Tag> tags) {
        RegionV regionV = checkRegion(regionId);
        List<Namespace> namespaces = new ArrayList<>();
        for (Map.Entry<String, NamespaceV> entry : new LinkedHashMap<>(regionV.namespaces).entrySet()) {
            NamespaceV value = entry.getValue();
            if (name != null && !value.name.contains(name)) {
                continue;
            }
            if (tags != null && (value.tags == null || !value.tags.containsAll(tags))) {
                continue;
            }
            namespaces.add(value.toNamespace());
        }
        return namespaces;
    }

    @Override
    public Namespace queryNamespace(String regionId, String namespaceId) {
        RegionV regionV = checkRegion(regionId);
        NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
        if (namespaceV == null) {
            return null;
        }
        return namespaceV.toNamespace();
    }

    @Override
    public Application createOrUpdateApplication(String regionId, String namespaceId, Application application) {
        NamespaceV namespaceV = checkNamespace(regionId, namespaceId);
        boolean create = application.getId() == null;
        if (create) {
            ApplicationV applicationV = new ApplicationV();
            applicationV.regionId = regionId;
            applicationV.namespaceId = namespaceId;
            applicationV.id = UUID.randomUUID().toString();
            applicationV.name = application.getName();
            applicationV.source = application.getSource();
            applicationV.sentinelEnable = application.getSentinelEnable();
            applicationV.switchEnable = application.getSwitchEnable();
            applicationV.tags = TagV.toTags(application.getTags());
            applicationV.extraInfo = "{}";

            if (applicationV.sentinelEnable == null) {
                applicationV.sentinelEnable = false;
            }
            if (applicationV.switchEnable == null) {
                applicationV.switchEnable = false;
            }

            namespaceV.applications.putIfAbsent(applicationV.id, applicationV);
            ApplicationV newApplicationV = namespaceV.applications.get(applicationV.id);
            return newApplicationV.toApplication();
        }
        else {
            ApplicationV applicationV = namespaceV.applications.get(application.getId());
            if (applicationV == null) {
                throw new RuntimeException("application not found: " + application.getId());
            }
            applicationV.name = application.getName();
            applicationV.source = application.getSource();
            if (application.getSentinelEnable() != null) {
                applicationV.sentinelEnable = application.getSentinelEnable();
            }
            if (application.getSwitchEnable() != null) {
                applicationV.switchEnable = application.getSwitchEnable();
            }
            applicationV.tags = TagV.toTags(application.getTags());

            return applicationV.toApplication();
        }
    }

    @Override
    public void deleteApplication(String regionId, String namespaceId, String appId) {
        RegionV regionV = checkRegion(regionId);
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                namespaceV.applications.remove(appId);
            }
        }
        else {
            for (Map.Entry<String, NamespaceV> entry : new LinkedHashMap<>(regionV.namespaces).entrySet()) {
                NamespaceV namespaceV = entry.getValue();
                for (Map.Entry<String, ApplicationV> entry2 : new LinkedHashMap<>(namespaceV.applications).entrySet()) {
                    ApplicationV applicationV = entry2.getValue();
                    if (applicationV.id.equals(appId)) {
                        namespaceV.applications.remove(appId);
                        break;
                    }
                }
            }
        }
    }

    @Override
    public List<Application> listApplication(String regionId, String namespaceId, String appName, String appId, Boolean sentinelEnable, Boolean switchEnable, List<Tag> tags) {
        RegionV regionV = checkRegion(regionId);
        List<Application> applications = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<String, ApplicationV> entry : new LinkedHashMap<>(interestedNamespace.applications).entrySet()) {
                ApplicationV applicationV = entry.getValue();
                if (appName != null && !applicationV.name.equals(appName)) {
                    continue;
                }
                if (appId != null && !applicationV.id.equals(appId)) {
                    continue;
                }
                if (sentinelEnable != null && !applicationV.sentinelEnable.equals(sentinelEnable)) {
                    continue;
                }
                if (switchEnable != null && !applicationV.switchEnable.equals(switchEnable)) {
                    continue;
                }
                if (tags != null && !applicationV.tags.containsAll(tags)) {
                    continue;
                }
                applications.add(applicationV.toApplication());
            }
        }
        return applications;
    }

    @Override
    public List<ApplicationInstance> listApplicationInstance(String regionId, String namespaceId, String appName, List<Tag> tags) {
        RegionV regionV = checkRegion(regionId);
        List<ApplicationInstance> applicationInstances = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<String, ApplicationV> entry : new LinkedHashMap<>(interestedNamespace.applications).entrySet()) {
                ApplicationV applicationV = entry.getValue();
                if (appName != null && !applicationV.name.equals(appName)) {
                    continue;
                }
                if (tags != null && !applicationV.tags.containsAll(tags)) {
                    continue;
                }
                for (ApplicationInstanceV applicationInstanceV : new ArrayList<>(applicationV.instances)) {
                    applicationInstances.add(applicationInstanceV.toApplicationInstance());
                }
            }
        }
        return applicationInstances;
    }

    // TODO
    private static final AtomicLong idGen = new AtomicLong();

    @Override
    public SwimmingLaneGroup createOrUpdateSwimmingLaneGroup(String regionId, String namespaceId, SwimmingLaneGroup swimmingLaneGroup) {
        NamespaceV namespaceV = checkNamespace(regionId, namespaceId);
        boolean create = swimmingLaneGroup.getId() == null;
        if (create) {
            SwimmingLaneGroupV swimmingLaneGroupV = new SwimmingLaneGroupV();
            swimmingLaneGroupV.regionId = regionId;
            swimmingLaneGroupV.namespaceId = namespaceId;
            swimmingLaneGroupV.id = idGen.incrementAndGet();
            swimmingLaneGroupV.name = swimmingLaneGroup.getName();
            swimmingLaneGroupV.status = swimmingLaneGroup.getStatus();
            swimmingLaneGroupV.entryAppId = swimmingLaneGroup.getEntryAppId();
            swimmingLaneGroupV.appIds = swimmingLaneGroup.getAppIds();
            swimmingLaneGroupV.messageQueueGrayEnable = swimmingLaneGroup.getMessageQueueGrayEnable();
            swimmingLaneGroupV.messageQueueFilterSide = swimmingLaneGroup.getMessageQueueFilterSide();
            swimmingLaneGroupV.recordCanaryDetail = swimmingLaneGroup.getRecordCanaryDetail();
            swimmingLaneGroupV.canaryModel = swimmingLaneGroup.getCanaryModel();

            if (swimmingLaneGroupV.status == null) {
                swimmingLaneGroupV.status = 1;
            }
            if (swimmingLaneGroupV.messageQueueGrayEnable == null) {
                swimmingLaneGroupV.messageQueueGrayEnable = false;
            }
            if (swimmingLaneGroupV.messageQueueFilterSide == null) {
                swimmingLaneGroupV.messageQueueFilterSide = "Client";
            }
            if (swimmingLaneGroupV.recordCanaryDetail == null) {
                swimmingLaneGroupV.recordCanaryDetail = false;
            }
            if (swimmingLaneGroupV.canaryModel == null) {
                swimmingLaneGroupV.canaryModel = 0;
            }

            namespaceV.swimmingLaneGroups.putIfAbsent(swimmingLaneGroupV.id, swimmingLaneGroupV);
            SwimmingLaneGroupV newSwimmingLaneGroupV = namespaceV.swimmingLaneGroups.get(swimmingLaneGroupV.id);
            return newSwimmingLaneGroupV.toSwimmingLaneGroup();
        }
        else {
            SwimmingLaneGroupV swimmingLaneGroupV = namespaceV.swimmingLaneGroups.get(swimmingLaneGroup.getId());
            if (swimmingLaneGroupV == null) {
                throw new RuntimeException("swimmingLaneGroup not found: " + swimmingLaneGroup.getId());
            }

            swimmingLaneGroupV.name = swimmingLaneGroup.getName();
            if (swimmingLaneGroup.getStatus() != null) {
                swimmingLaneGroupV.status = swimmingLaneGroup.getStatus();
            }
            swimmingLaneGroupV.entryAppId = swimmingLaneGroup.getEntryAppId();
            swimmingLaneGroupV.appIds = swimmingLaneGroup.getAppIds();
            if (swimmingLaneGroup.getMessageQueueGrayEnable() != null) {
                swimmingLaneGroupV.messageQueueGrayEnable = swimmingLaneGroup.getMessageQueueGrayEnable();
            }
            if (swimmingLaneGroup.getMessageQueueFilterSide() != null) {
                swimmingLaneGroupV.messageQueueFilterSide = swimmingLaneGroup.getMessageQueueFilterSide();
            }
            if (swimmingLaneGroup.getRecordCanaryDetail() != null) {
                swimmingLaneGroupV.recordCanaryDetail = swimmingLaneGroup.getRecordCanaryDetail();
            }
            if (swimmingLaneGroup.getCanaryModel() != null) {
                swimmingLaneGroupV.canaryModel = swimmingLaneGroup.getCanaryModel();
            }

            return swimmingLaneGroupV.toSwimmingLaneGroup();
        }
    }

    @Override
    public void deleteSwimmingLaneGroup(String regionId, String namespaceId, Long groupId, String name) {
        RegionV regionV = checkRegion(regionId);
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                if (groupId != null && swimmingLaneGroupV.id.equals(groupId)) {
                    interestedNamespace.swimmingLaneGroups.remove(groupId);
                    break;
                }
                if (name != null && swimmingLaneGroupV.name.equals(name)) {
                    interestedNamespace.swimmingLaneGroups.remove(swimmingLaneGroupV.id);
                }
                if (groupId == null && name == null) {
                    interestedNamespace.swimmingLaneGroups.remove(swimmingLaneGroupV.id);
                }
            }
        }
    }

    @Override
    public List<SwimmingLaneGroup> listSwimmingLaneGroups(String regionId, String namespaceId) {
        RegionV regionV = checkRegion(regionId);
        List<SwimmingLaneGroup> swimmingLaneGroups = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                swimmingLaneGroups.add(swimmingLaneGroupV.toSwimmingLaneGroup());
            }
        }
        return swimmingLaneGroups;
    }

    @Override
    public SwimmingLane createOrUpdateSwimmingLane(String regionId, String namespaceId, SwimmingLane swimmingLane) {
        NamespaceV namespaceV = checkNamespace(regionId, namespaceId);
        SwimmingLaneGroupV swimmingLaneGroupV = namespaceV.swimmingLaneGroups.get(swimmingLane.getGroupId());
        if (swimmingLaneGroupV == null) {
            throw new RuntimeException("swimmingLaneGroup not found: " + swimmingLane.getGroupId());
        }
        boolean create = swimmingLane.getId() == null;
        if (create) {
            SwimmingLaneV swimmingLaneV = new SwimmingLaneV();
            swimmingLaneV.regionId = regionId;
            // swimmingLaneV.namespaceId = namespaceId;
            swimmingLaneV.id = idGen.incrementAndGet();
            swimmingLaneV.name = swimmingLane.getName();
            swimmingLaneV.groupId = swimmingLane.getGroupId();
            swimmingLaneV.tag = swimmingLane.getTag();
            swimmingLaneV.enable = swimmingLane.getEnable();
            swimmingLaneV.enableRules = swimmingLane.getEnableRules();
            swimmingLaneV.entryRules = EntryRuleV.toEntryRules(swimmingLane.getEntryRules());

            if (swimmingLaneV.enable == null) {
                swimmingLaneV.enable = true;
            }
            if (swimmingLaneV.enableRules == null) {
                swimmingLaneV.enableRules = true;
            }

            swimmingLaneGroupV.swimmingLanes.putIfAbsent(swimmingLaneV.id, swimmingLaneV);
            SwimmingLaneV newSwimmingLaneV = swimmingLaneGroupV.swimmingLanes.get(swimmingLaneV.id);
            return newSwimmingLaneV.toSwimmingLane();
        }
        else {
            SwimmingLaneV swimmingLaneV = swimmingLaneGroupV.swimmingLanes.get(swimmingLane.getId());
            if (swimmingLaneV == null) {
                throw new RuntimeException("SwimmingLane not found: " + swimmingLane.getId());
            }
            swimmingLaneV.name = swimmingLane.getName();
            swimmingLaneV.tag = swimmingLane.getTag();
            if (swimmingLane.getEnable() != null) {
                swimmingLaneV.enable = swimmingLane.getEnable();
            }
            if (swimmingLane.getEnableRules() != null) {
                swimmingLaneV.enableRules = swimmingLane.getEnableRules();
            }
            swimmingLaneV.entryRules = EntryRuleV.toEntryRules(swimmingLane.getEntryRules());
            return swimmingLaneV.toSwimmingLane();
        }
    }

    @Override
    public void deleteSwimmingLane(String regionId, String namespaceId, Long laneId) {
        RegionV regionV = checkRegion(regionId);
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                for (Map.Entry<Long, SwimmingLaneV> entry2 : new LinkedHashMap<>(swimmingLaneGroupV.swimmingLanes).entrySet()) {
                    SwimmingLaneV swimmingLaneV = entry2.getValue();
                    if (swimmingLaneV.id.equals(laneId)) {
                        swimmingLaneGroupV.swimmingLanes.remove(laneId);
                        break;
                    }
                }
            }
        }
    }

    @Override
    public List<SwimmingLane> listSwimmingLanes(String regionId, String namespaceId, Long groupId) {
        RegionV regionV = checkRegion(regionId);
        List<SwimmingLane> swimmingLanes = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                if (swimmingLaneGroupV.id.equals(groupId)) {
                    for (Map.Entry<Long, SwimmingLaneV> entry2 : new LinkedHashMap<>(swimmingLaneGroupV.swimmingLanes).entrySet()) {
                        SwimmingLaneV swimmingLaneV = entry2.getValue();
                        swimmingLanes.add(swimmingLaneV.toSwimmingLane());
                    }
                }
            }
        }
        return swimmingLanes;
    }

    @Override
    public SwimmingLane querySwimmingLane(String regionId, String namespaceId, Long laneId) {
        RegionV regionV = checkRegion(regionId);
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                for (Map.Entry<Long, SwimmingLaneV> entry2 : new LinkedHashMap<>(swimmingLaneGroupV.swimmingLanes).entrySet()) {
                    SwimmingLaneV swimmingLaneV = entry2.getValue();
                    if (swimmingLaneV.id.equals(laneId)) {
                        return swimmingLaneV.toSwimmingLane();
                    }
                }
            }
        }
        return null;
    }

    @Override
    public List<String> getTagsBySwimmingLaneGroupId(String regionId, String namespaceId, Long groupId) {
        RegionV regionV = checkRegion(regionId);
        List<String> tags = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<Long, SwimmingLaneGroupV> entry : new LinkedHashMap<>(interestedNamespace.swimmingLaneGroups).entrySet()) {
                SwimmingLaneGroupV swimmingLaneGroupV = entry.getValue();
                if (swimmingLaneGroupV.id.equals(groupId)) {
                    for (Map.Entry<Long, SwimmingLaneV> entry2 : new LinkedHashMap<>(swimmingLaneGroupV.swimmingLanes).entrySet()) {
                        SwimmingLaneV swimmingLaneV = entry2.getValue();
                        tags.add(swimmingLaneV.tag);
                    }
                }
            }
        }
        return tags;
    }

    @Override
    public List<Application> listApplicationBySwimmingLaneGroupTags(String regionId, String namespaceId, Long groupId, List<Tag> tags) {
        NamespaceV namespaceV = checkNamespace(regionId, namespaceId);
        List<Application> applications = new ArrayList<>();
        SwimmingLaneGroupV swimmingLaneGroupV = namespaceV.swimmingLaneGroups.get(groupId);
        if (swimmingLaneGroupV == null) {
            return applications;
        }
        String appIds = swimmingLaneGroupV.appIds;
        if (appIds == null) {
            return applications;
        }
        String[] appIdArray = appIds.split(",");
        for (String appId : appIdArray) {
            ApplicationV applicationV = namespaceV.applications.get(appId);
            if (tags == null || applicationV.tags.containsAll(tags)) {
                applications.add(applicationV.toApplication());
            }
        }
        return applications;
    }

    @Override
    public TagPolicy createOrUpdateTagPolicy(String regionId, String namespaceId, TagPolicy tagPolicy) {
        NamespaceV namespaceV = checkNamespace(regionId, namespaceId);
        ApplicationV applicationV = null;
        for (Map.Entry<String, ApplicationV> entry : new LinkedHashMap<>(namespaceV.applications).entrySet()) {
            String appName = entry.getValue().name;
            if (appName.equals(tagPolicy.getAppName())) {
                applicationV = entry.getValue();
                break;
            }
        }
        if (applicationV == null) {
            throw new RuntimeException("Application not found: " + tagPolicy.getAppName());
        }
        boolean create = tagPolicy.getId() == null;
        if (create) {
            TagPolicyV tagPolicyV = new TagPolicyV();
            tagPolicyV.id = idGen.incrementAndGet();
            tagPolicyV.regionId = regionId;
            tagPolicyV.namespaceId = namespaceId;
            tagPolicyV.appName = tagPolicy.getAppName();
            tagPolicyV.rules = tagPolicy.getRules();
            tagPolicyV.enable = tagPolicy.getEnable();
            tagPolicyV.rate = tagPolicy.getRate();
            tagPolicyV.remove = tagPolicy.getRemove();

            if (tagPolicyV.enable == null) {
                tagPolicyV.enable = true;
            }
            if (tagPolicyV.rate == null) {
                tagPolicyV.rate = 100;
            }
            if (tagPolicyV.remove == null) {
                tagPolicyV.remove = true;
            }
            applicationV.tagPolicy = tagPolicyV;
            return tagPolicyV.toTagPolicy();
        }
        else {
            TagPolicyV tagPolicyV = applicationV.tagPolicy;
            if (tagPolicyV == null) {
                throw new RuntimeException("TagPolicy not found: " + tagPolicy.getId());
            }
            tagPolicyV.rules = tagPolicy.getRules();
            if (tagPolicy.getEnable() != null) {
                tagPolicyV.enable = tagPolicy.getEnable();
            }
            if (tagPolicy.getRate() != null) {
                tagPolicyV.rate = tagPolicy.getRate();
            }
            if (tagPolicy.getRemove() != null) {
                tagPolicyV.remove = tagPolicy.getRemove();
            }
            return tagPolicyV.toTagPolicy();
        }
    }

    @Override
    public List<TagPolicy> listTagPolicies(String regionId, String namespaceId, String source, String appName) {
        RegionV regionV = checkRegion(regionId);
        List<TagPolicy> tagPolicies = new ArrayList<>();
        List<NamespaceV> interestedNamespaces = new ArrayList<>();
        if (namespaceId != null) {
            NamespaceV namespaceV = regionV.namespaces.get(namespaceId);
            if (namespaceV != null) {
                interestedNamespaces.add(namespaceV);
            }
        }
        else {
            interestedNamespaces.addAll(regionV.namespaces.values());
        }
        for (NamespaceV interestedNamespace : interestedNamespaces) {
            for (Map.Entry<String, ApplicationV> entry : new LinkedHashMap<>(interestedNamespace.applications).entrySet()) {
                ApplicationV applicationV = entry.getValue();
                if (applicationV.name.equals(appName)) {
                    TagPolicyV tagPolicyV = applicationV.tagPolicy;
                    if (tagPolicyV != null) {
                        tagPolicies.add(tagPolicyV.toTagPolicy());
                    }
                }
            }
        }
        return tagPolicies;
    }

    public Map<String, RegionV> getRegions() {
        return regions;
    }

    public void setRegions(Map<String, RegionV> regions) {
        this.regions = regions;
    }

    public static class RegionV {
        private String id;
        private final Map<String, NamespaceV> namespaces = new ConcurrentHashMap<>();
        public Region toRegion() {
            Region region = new Region();
            region.setId(id);
            return region;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Map<String, NamespaceV> getNamespaces() {
            return namespaces;
        }
    }

    public static class NamespaceV {
        private String regionId;
        private String id;
        private String name;
        private String describe;
        private List<TagV> tags;
        private final Map<String, ApplicationV> applications = new ConcurrentHashMap<>();
        private final Map<Long, SwimmingLaneGroupV> swimmingLaneGroups = new ConcurrentHashMap<>();

        public Namespace toNamespace() {
            Namespace namespace = new Namespace();
            namespace.setRegionId(regionId);
            namespace.setId(id);
            namespace.setName(name);
            namespace.setDescribe(describe);
            namespace.setTags(TagV.toTags(tags));
            return namespace;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescribe() {
            return describe;
        }

        public void setDescribe(String describe) {
            this.describe = describe;
        }

        public List<TagV> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<TagV> tags) {
            this.tags = tags;
        }

        public Map<String, ApplicationV> getApplications() {
            return applications;
        }

        public Map<Long, SwimmingLaneGroupV> getSwimmingLaneGroups() {
            return swimmingLaneGroups;
        }
    }

    public static class ApplicationV {
        private String regionId;
        private String namespaceId;
        private String id;
        private String name;
        private String source;
        private Boolean sentinelEnable;
        private Boolean switchEnable;
        private List<TagV> tags;
        private String extraInfo; // readonly
        private TagPolicyV tagPolicy;
        private final List<ApplicationInstanceV> instances = new CopyOnWriteArrayList<>();
        public Application toApplication() {
            Application application = new Application();
            application.setRegionId(regionId);
            application.setNamespaceId(namespaceId);
            application.setId(id);
            application.setName(name);
            application.setSource(source);
            application.setSentinelEnable(sentinelEnable);
            application.setSwitchEnable(switchEnable);
            application.setTags(TagV.toTags(tags));
            application.setExtraInfo(extraInfo);
            return application;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

        public String getNamespaceId() {
            return namespaceId;
        }

        public void setNamespaceId(String namespaceId) {
            this.namespaceId = namespaceId;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public Boolean getSentinelEnable() {
            return sentinelEnable;
        }

        public void setSentinelEnable(Boolean sentinelEnable) {
            this.sentinelEnable = sentinelEnable;
        }

        public Boolean getSwitchEnable() {
            return switchEnable;
        }

        public void setSwitchEnable(Boolean switchEnable) {
            this.switchEnable = switchEnable;
        }

        public List<TagV> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<TagV> tags) {
            this.tags = tags;
        }

        public String getExtraInfo() {
            return extraInfo;
        }

        public void setExtraInfo(String extraInfo) {
            this.extraInfo = extraInfo;
        }

        public TagPolicyV getTagPolicy() {
            return tagPolicy;
        }

        public void setTagPolicy(TagPolicyV tagPolicy) {
            this.tagPolicy = tagPolicy;
        }

        public List<ApplicationInstanceV> getInstances() {
            return instances;
        }
    }

    public static class ApplicationInstanceV {
        private String appId;
        private String ip;
        private List<TagV> tags;
        private String port;
        public ApplicationInstance toApplicationInstance() {
            ApplicationInstance applicationInstance = new ApplicationInstance();
            applicationInstance.setAppId(appId);
            applicationInstance.setIp(ip);
            applicationInstance.setTags(TagV.toTags(tags));
            applicationInstance.setPort(port);
            return applicationInstance;
        }

        public String getAppId() {
            return appId;
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public List<TagV> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<TagV> tags) {
            this.tags = tags;
        }

        public String getPort() {
            return port;
        }

        public void setPort(String port) {
            this.port = port;
        }
    }

    public static class SwimmingLaneGroupV {
        private String regionId;
        private String namespaceId;
        private Long id;
        private String name;
        private Integer status;
        private String entryAppId;
        private String appIds;
        private Boolean messageQueueGrayEnable;
        private String messageQueueFilterSide;
        private Boolean recordCanaryDetail;
        private Integer canaryModel;
        private final Map<Long, SwimmingLaneV> swimmingLanes = new ConcurrentHashMap<>();
        public SwimmingLaneGroup toSwimmingLaneGroup() {
            SwimmingLaneGroup swimmingLaneGroup = new SwimmingLaneGroup();
            swimmingLaneGroup.setRegionId(regionId);
            swimmingLaneGroup.setNamespaceId(namespaceId);
            swimmingLaneGroup.setId(id);
            swimmingLaneGroup.setName(name);
            swimmingLaneGroup.setStatus(status);
            swimmingLaneGroup.setEntryAppId(entryAppId);
            swimmingLaneGroup.setAppIds(appIds);
            swimmingLaneGroup.setMessageQueueGrayEnable(messageQueueGrayEnable);
            swimmingLaneGroup.setMessageQueueFilterSide(messageQueueFilterSide);
            swimmingLaneGroup.setRecordCanaryDetail(recordCanaryDetail);
            swimmingLaneGroup.setCanaryModel(canaryModel);
            return swimmingLaneGroup;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

        public String getNamespaceId() {
            return namespaceId;
        }

        public void setNamespaceId(String namespaceId) {
            this.namespaceId = namespaceId;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getEntryAppId() {
            return entryAppId;
        }

        public void setEntryAppId(String entryAppId) {
            this.entryAppId = entryAppId;
        }

        public String getAppIds() {
            return appIds;
        }

        public void setAppIds(String appIds) {
            this.appIds = appIds;
        }

        public Boolean getMessageQueueGrayEnable() {
            return messageQueueGrayEnable;
        }

        public void setMessageQueueGrayEnable(Boolean messageQueueGrayEnable) {
            this.messageQueueGrayEnable = messageQueueGrayEnable;
        }

        public String getMessageQueueFilterSide() {
            return messageQueueFilterSide;
        }

        public void setMessageQueueFilterSide(String messageQueueFilterSide) {
            this.messageQueueFilterSide = messageQueueFilterSide;
        }

        public Boolean getRecordCanaryDetail() {
            return recordCanaryDetail;
        }

        public void setRecordCanaryDetail(Boolean recordCanaryDetail) {
            this.recordCanaryDetail = recordCanaryDetail;
        }

        public Integer getCanaryModel() {
            return canaryModel;
        }

        public void setCanaryModel(Integer canaryModel) {
            this.canaryModel = canaryModel;
        }

        public Map<Long, SwimmingLaneV> getSwimmingLanes() {
            return swimmingLanes;
        }
    }

    public static class SwimmingLaneV {
        private String regionId;
        private Long id;
        private String name;
        private Long groupId;
        private String tag;
        private Boolean enable;
        private Boolean         enableRules;
        private List<EntryRule> entryRules;
        public SwimmingLane toSwimmingLane() {
            SwimmingLane swimmingLane = new SwimmingLane();
            swimmingLane.setRegionId(regionId);
            swimmingLane.setId(id);
            swimmingLane.setName(name);
            swimmingLane.setGroupId(groupId);
            swimmingLane.setTag(tag);
            swimmingLane.setEnable(enable);
            swimmingLane.setEnableRules(enableRules);
            swimmingLane.setEntryRules(EntryRuleV.toEntryRules(entryRules));
            return swimmingLane;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getGroupId() {
            return groupId;
        }

        public void setGroupId(Long groupId) {
            this.groupId = groupId;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public Boolean getEnable() {
            return enable;
        }

        public void setEnable(Boolean enable) {
            this.enable = enable;
        }

        public Boolean getEnableRules() {
            return enableRules;
        }

        public void setEnableRules(Boolean enableRules) {
            this.enableRules = enableRules;
        }

        public List<EntryRule> getEntryRules() {
            if (this.entryRules == null) {
                this.entryRules = new ArrayList<>();
            }
            return entryRules;
        }

        public void setEntryRules(List<EntryRule> entryRules) {
            this.entryRules = entryRules;
        }
    }

    public static class TagV {
        private String key;
        private String value;
        public static List<TagV> toTags(String tags) {
            return JSON.parseArray(tags, TagV.class);
        }
        public static String toTags(List<TagV> tags) {
            if (tags == null) {
                return null;
            }
            return JSON.toJSONString(tags);
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    public static class EntryRuleV {
        public static List<EntryRule> toEntryRules(String entryRules) {
            return JSON.parseArray(entryRules, EntryRule.class);
        }
        public static String toEntryRules(List<EntryRule> entryRules) {
            if (entryRules == null) {
                return null;
            }
            return JSON.toJSONString(entryRules);
        }

    }

    public static class TagPolicyV {
        private Long id;
        private String regionId;
        private String namespaceId;
        private String appName;
        private String rules;
        private Boolean enable;
        private Integer rate; // ?
        private Boolean remove; // ?
        public TagPolicy toTagPolicy() {
            TagPolicy tagPolicy = new TagPolicy();
            tagPolicy.setId(id);
            tagPolicy.setRegionId(regionId);
            tagPolicy.setNamespaceId(namespaceId);
            tagPolicy.setAppName(appName);
            tagPolicy.setRules(rules);
            tagPolicy.setEnable(enable);
            tagPolicy.setRate(rate);
            tagPolicy.setRemove(remove);
            return tagPolicy;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getRegionId() {
            return regionId;
        }

        public void setRegionId(String regionId) {
            this.regionId = regionId;
        }

        public String getNamespaceId() {
            return namespaceId;
        }

        public void setNamespaceId(String namespaceId) {
            this.namespaceId = namespaceId;
        }

        public String getAppName() {
            return appName;
        }

        public void setAppName(String appName) {
            this.appName = appName;
        }

        public String getRules() {
            return rules;
        }

        public void setRules(String rules) {
            this.rules = rules;
        }

        public Boolean getEnable() {
            return enable;
        }

        public void setEnable(Boolean enable) {
            this.enable = enable;
        }

        public Integer getRate() {
            return rate;
        }

        public void setRate(Integer rate) {
            this.rate = rate;
        }

        public Boolean getRemove() {
            return remove;
        }

        public void setRemove(Boolean remove) {
            this.remove = remove;
        }
    }
}
