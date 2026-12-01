// package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.api;
//
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.GovernanceRepository;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Application;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.ApplicationInstance;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Namespace;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Region;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.SwimmingLane;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.SwimmingLaneGroup;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Tag;
// import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.TagPolicy;
// import org.springframework.util.CollectionUtils;
// import org.springframework.web.bind.annotation.*;
//
// import javax.annotation.Resource;
// import java.util.ArrayList;
// import java.util.List;
//
// @RestController
// @RequestMapping("/governance")
// public class GovernanceApi {
//
//     @Resource
//     private GovernanceRepository governanceRepository;
//
//     @GetMapping("/regions")
//     public List<Region> listRegions() {
//         return governanceRepository.listRegions();
//     }
//
//     @PostMapping("/region")
//     public void createRegion(@RequestParam("regionId") String regionId) {
//         governanceRepository.createRegion(regionId);
//     }
//
//     @DeleteMapping("/region")
//     public void deleteRegion(@RequestParam("regionId") String regionId) {
//         governanceRepository.deleteRegion(regionId);
//     }
//
//     @GetMapping("/namespaces")
//     public List<Namespace> listNamespaces(@RequestParam String regionId,
//                                           @RequestParam(required = false) String name,
//                                           @RequestParam(required = false) List<String> tags) {
//         return governanceRepository.listNamespaces(regionId, name, convertTags(tags));
//     }
//
//     @GetMapping("/namespace")
//     public Namespace queryNamespace(@RequestParam("regionId") String regionId,
//                                     @RequestParam("namespaceId") String namespaceId) {
//         return governanceRepository.queryNamespace(regionId, namespaceId);
//     }
//
//     @PostMapping("/namespace")
//     public Namespace createOrUpdateNamespace(@RequestParam("regionId") String regionId,
//                                              @RequestParam(value = "id", required = false) String id,
//                                              @RequestParam("name") String name,
//                                              @RequestParam("describe") String describe,
//                                              @RequestParam("tags") String tags) {
//         Namespace namespace = new Namespace();
//         namespace.setId(id);
//         namespace.setName(name);
//         namespace.setDescribe(describe);
//         namespace.setTags(tags);
//         return governanceRepository.createOrUpdateNamespace(regionId, namespace);
//     }
//
//     @DeleteMapping("/namespace")
//     public void deleteNamespace(@RequestParam("regionId") String regionId,
//                                 @RequestParam("namespaceId") String namespaceId) {
//         governanceRepository.deleteNamespace(regionId, namespaceId);
//     }
//
//     @PostMapping("/application")
//     public Application createOrUpdateApplication(@RequestParam("regionId") String regionId,
//                                                  @RequestParam("namespaceId") String namespaceId,
//                                                  @RequestParam(value = "id", required = false) String id,
//                                                  @RequestParam("name") String name,
//                                                  @RequestParam(value = "source", required = false) String source,
//                                                  @RequestParam(value = "sentinelEnable", required = false) Boolean sentinelEnable,
//                                                  @RequestParam(value = "switchEnable", required = false) Boolean switchEnable,
//                                                  @RequestParam(value = "tags", required = false) String tags) {
//         Application application = new Application();
//         application.setId(id);
//         application.setName(name);
//         application.setSource(source);
//         application.setSentinelEnable(sentinelEnable);
//         application.setSwitchEnable(switchEnable);
//         application.setTags(tags);
//         return governanceRepository.createOrUpdateApplication(regionId, namespaceId, application);
//     }
//
//     @DeleteMapping("/application")
//     public void deleteApplication(@RequestParam("regionId") String regionId,
//                                   @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                   @RequestParam("appId") String appId) {
//         governanceRepository.deleteApplication(regionId, namespaceId, appId);
//     }
//
//     @GetMapping("/applications")
//     public List<Application> listApplication(@RequestParam("regionId") String regionId,
//                                              @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                              @RequestParam(value = "appName", required = false) String appName,
//                                              @RequestParam(value = "appId", required = false) String appId,
//                                              @RequestParam(value = "sentinelEnable", required = false) Boolean sentinelEnable,
//                                              @RequestParam(value = "switchEnable", required = false) Boolean switchEnable,
//                                              @RequestParam(value = "tags", required = false) List<String> tags) {
//         return governanceRepository.listApplication(regionId, namespaceId, appName, appId, sentinelEnable,
//             switchEnable, convertTags(tags));
//     }
//
//     @GetMapping("/applicationInstances")
//     public List<ApplicationInstance> listApplicationInstance(@RequestParam("regionId") String regionId,
//                                                              @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                                              @RequestParam(value = "appName", required = false) String appName,
//                                                              @RequestParam(value = "tags", required = false) List<String> tags) {
//         return governanceRepository.listApplicationInstance(regionId, namespaceId, appName, convertTags(tags));
//     }
//
//     @PostMapping("/swimmingLaneGroup")
//     public SwimmingLaneGroup createOrUpdateSwimmingLaneGroup(@RequestParam("regionId") String regionId,
//                                                              @RequestParam("namespaceId") String namespaceId,
//                                                              @RequestParam(value = "id", required = false) Long id,
//                                                              @RequestParam("name") String name,
//                                                              @RequestParam(value = "status", required = false) Integer status,
//                                                              @RequestParam(value = "entryAppId", required = false) String entryAppId,
//                                                              @RequestParam(value = "appIds", required = false) String appIds,
//                                                              @RequestParam(value = "messageQueueGrayEnable", required = false) Boolean messageQueueGrayEnable,
//                                                              @RequestParam(value = "messageQueueFilterSide", required = false) String messageQueueFilterSide,
//                                                              @RequestParam(value = "recordCanaryDetail", required = false) Boolean recordCanaryDetail,
//                                                              @RequestParam(value = "canaryModel", required = false) Integer canaryModel) {
//         SwimmingLaneGroup swimmingLaneGroup = new SwimmingLaneGroup();
//         swimmingLaneGroup.setId(id);
//         swimmingLaneGroup.setName(name);
//         swimmingLaneGroup.setStatus(status);
//         swimmingLaneGroup.setEntryAppId(entryAppId);
//         swimmingLaneGroup.setAppIds(appIds);
//         swimmingLaneGroup.setMessageQueueGrayEnable(messageQueueGrayEnable);
//         swimmingLaneGroup.setMessageQueueFilterSide(messageQueueFilterSide);
//         swimmingLaneGroup.setRecordCanaryDetail(recordCanaryDetail);
//         swimmingLaneGroup.setCanaryModel(canaryModel);
//         return governanceRepository.createOrUpdateSwimmingLaneGroup(regionId, namespaceId, swimmingLaneGroup);
//     }
//
//     @DeleteMapping("/swimmingLaneGroup")
//     public void deleteSwimmingLaneGroup(@RequestParam("regionId") String regionId,
//                                         @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                         @RequestParam(value = "groupId", required = false) Long groupId,
//                                         @RequestParam(value = "name", required = false) String name) {
//         governanceRepository.deleteSwimmingLaneGroup(regionId, namespaceId, groupId, name);
//     }
//
//     @GetMapping("/swimmingLaneGroups")
//     public List<SwimmingLaneGroup> listSwimmingLaneGroups(@RequestParam("regionId") String regionId,
//                                                            @RequestParam(value = "namespaceId", required = false) String namespaceId) {
//         return governanceRepository.listSwimmingLaneGroups(regionId, namespaceId);
//     }
//
//     @PostMapping("/swimmingLane")
//     public SwimmingLane createOrUpdateSwimmingLane(@RequestParam("regionId") String regionId,
//                                                    @RequestParam("namespaceId") String namespaceId,
//                                                    @RequestParam(value = "id", required = false) Long id,
//                                                    @RequestParam("name") String name,
//                                                    @RequestParam(value = "groupId", required = false) Long groupId,
//                                                    @RequestParam(value = "tag", required = false) String tag,
//                                                    @RequestParam(value = "enable", required = false) Boolean enable,
//                                                    @RequestParam(value = "enableRules", required = false) Boolean enableRules,
//                                                    @RequestParam(value = "entryRules", required = false) String entryRules) {
//         SwimmingLane swimmingLane = new SwimmingLane();
//         swimmingLane.setId(id);
//         swimmingLane.setName(name);
//         swimmingLane.setGroupId(groupId);
//         swimmingLane.setTag(tag);
//         swimmingLane.setEnable(enable);
//         swimmingLane.setEnableRules(enableRules);
//         swimmingLane.setEntryRules(entryRules);
//         return governanceRepository.createOrUpdateSwimmingLane(regionId, namespaceId, swimmingLane);
//     }
//
//     @DeleteMapping("/swimmingLane")
//     public void deleteSwimmingLane(@RequestParam("regionId") String regionId,
//                                    @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                    @RequestParam("laneId") Long laneId) {
//         governanceRepository.deleteSwimmingLane(regionId, namespaceId, laneId);
//     }
//
//     @GetMapping("/swimmingLanes")
//     public List<SwimmingLane> listSwimmingLanes(@RequestParam("regionId") String regionId,
//                                                  @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                                  @RequestParam("groupId") Long groupId) {
//         return governanceRepository.listSwimmingLanes(regionId, namespaceId, groupId);
//     }
//
//     @GetMapping("/swimmingLane")
//     public SwimmingLane querySwimmingLane(@RequestParam("regionId") String regionId,
//                                           @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                           @RequestParam("laneId") Long laneId) {
//         return governanceRepository.querySwimmingLane(regionId, namespaceId, laneId);
//     }
//
//     @GetMapping("/swimmingLaneGroupTags")
//     public List<String> getTagsBySwimmingLaneGroupId(@RequestParam("regionId") String regionId,
//                                                       @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                                       @RequestParam("groupId") Long groupId) {
//         return governanceRepository.getTagsBySwimmingLaneGroupId(regionId, namespaceId, groupId);
//     }
//
//     @GetMapping("/applicationsBySwimmingLaneGroupTags")
//     public List<Application> listApplicationBySwimmingLaneGroupTags(@RequestParam("regionId") String regionId,
//                                                                     @RequestParam("namespaceId") String namespaceId,
//                                                                     @RequestParam("groupId") Long groupId,
//                                                                     @RequestParam(value = "tags", required = false) List<String> tags) {
//         return governanceRepository.listApplicationBySwimmingLaneGroupTags(regionId, namespaceId, groupId,
//             convertTags(tags));
//     }
//
//     @PostMapping("/tagPolicy")
//     public TagPolicy createOrUpdateTagPolicy(@RequestParam("regionId") String regionId,
//                                              @RequestParam("namespaceId") String namespaceId,
//                                              @RequestParam(value = "id", required = false) Long id,
//                                              @RequestParam(value = "appName", required = false) String appName,
//                                              @RequestParam(value = "rules", required = false) String rules,
//                                              @RequestParam(value = "enable", required = false) Boolean enable,
//                                              @RequestParam(value = "rate", required = false) Integer rate,
//                                              @RequestParam(value = "remove", required = false) Boolean remove) {
//         TagPolicy tagPolicy = new TagPolicy();
//         tagPolicy.setId(id);
//         tagPolicy.setAppName(appName);
//         tagPolicy.setRules(rules);
//         tagPolicy.setEnable(enable);
//         tagPolicy.setRate(rate);
//         tagPolicy.setRemove(remove);
//         return governanceRepository.createOrUpdateTagPolicy(regionId, namespaceId, tagPolicy);
//     }
//
//     @GetMapping("/tagPolicies")
//     public List<TagPolicy> listTagPolicies(@RequestParam("regionId") String regionId,
//                                            @RequestParam(value = "namespaceId", required = false) String namespaceId,
//                                            @RequestParam(value = "source", required = false) String source,
//                                            @RequestParam("appName") String appName) {
//         return governanceRepository.listTagPolicies(regionId, namespaceId, source, appName);
//     }
//
//     private List<Tag> convertTags(List<String> tags) {
//         List<Tag> tagsQuery = null;
//         if (!CollectionUtils.isEmpty(tags)) {
//             tagsQuery = new ArrayList<>();
//             for (String tag : tags) {
//                 String[] split = tag.split(":");
//                 if (split.length != 2) {
//                     continue;
//                 }
//                 Tag t = new Tag();
//                 t.setKey(split[0].trim());
//                 t.setValue(split[1].trim());
//                 tagsQuery.add(t);
//             }
//         }
//         return tagsQuery;
//     }
// }
