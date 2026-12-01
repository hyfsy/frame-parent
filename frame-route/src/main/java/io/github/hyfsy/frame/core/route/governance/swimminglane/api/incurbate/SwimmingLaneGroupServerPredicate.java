
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import java.net.URI;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.EntryRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.Conditioner;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.ListWeight;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.LongValuePredicate;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Cond;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Condition;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Operator;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.RestItemType;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.DynamicRouteRequest;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import io.github.hyfsy.frame.common.concurrent.Baggage;
import io.github.hyfsy.frame.core.route.*;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Application;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.SwimmingLaneGroup;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * TODO 系统服务未达到这种级别，本地没法搞，待后续体量上来了再测试
 * <p>
 * 参考：
 * <p>
 * <a href="https://help.aliyun.com/zh/mse"><i>面向开源生态的一站式微服务平台-微服务引擎-阿里云</i></a>
 * <p>
 * <a href="https://api.aliyun.com/document/mse/2019-05-31/overview"><i>微服务引擎_API文档-阿里云OpenAPI开发者门户</i></a>
 */
public class SwimmingLaneGroupServerPredicate implements ServerPredicate {

    public static final String KEY_IN_SL = "X-IN_SL";
    public static final String KEY_TAG = "X-SL-TAG";
    public static final String KEY_SL_ID = "X-SL-ID";
    public static final String KEY_SLG_ID = "X-SLG-ID";

    @Resource
    private GovernanceRepository governanceRepository;

    @Resource
    private RequestContextProvider requestContextProvider;

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {

        String regionId = AppInfo.getRegionId();
        String namespaceId = AppInfo.getNamespaceId();

        List<SwimmingLaneGroup> swimmingLaneGroups = governanceRepository.listSwimmingLaneGroups(regionId, namespaceId);
        swimmingLaneGroups = swimmingLaneGroups.stream()
                .filter(g -> g.getStatus() == 1)
                .filter(g -> matchEntryApp(g.getEntryAppId()))
                .collect(Collectors.toList());

        boolean isEntryApp = !swimmingLaneGroups.isEmpty();
        if (isEntryApp) {

            // boolean filterByBaseFallback = !swimmingLaneGroups.isEmpty();

            // 需要配置侧保证规则路由不冲突，不要团队A走了团队B的泳道组

            SwimmingLane matchSwimmingLane = matchSwimmingLane(swimmingLaneGroups);
            SwimmingLaneGroup matchSwimmingLaneGroup = findSwimmingLaneGroup(matchSwimmingLane, swimmingLaneGroups);

            // 移除其他地方的流量到本入口的数据，避免外部流量造成污染
            // Baggage.removeUserData(KEY_TAG);
            Baggage.removeUserData(KEY_SL_ID);
            Baggage.removeUserData(KEY_SLG_ID);

            if (matchSwimmingLane != null) {
                RouteDataBinder.getRouteData().setTag(matchSwimmingLane.getTag());
                // appId 本质上就是 appName/serviceId
                // servers = filterServerByAppIds(servers, matchSwimmingLaneGroup.getAppIds());
                servers = ServerFilters.filterServerByTagAndFallbackToBase(servers, matchSwimmingLane.getTag());

                Baggage.putAttachment(SwimmingLane.class.getName(), matchSwimmingLane);
                Baggage.putAttachment(SwimmingLaneGroup.class.getName(), matchSwimmingLaneGroup);
                // Baggage.putUserData(KEY_TAG, matchSwimmingLane.getTag());
                Baggage.putUserData(KEY_SL_ID, String.valueOf(matchSwimmingLane.getId()));
                Baggage.putUserData(KEY_SLG_ID, String.valueOf(matchSwimmingLaneGroup.getId()));
            }
            else {
                RouteDataBinder.getRouteData().setTag(TagConstants.BASE);
            }

            Baggage.putUserData(KEY_IN_SL, "true"); // 标记泳道开启
            Baggage.putUserData(TagRouteServerPredicate.KEY_KEEP_TRANSFER, "true");
            return servers;
        }

        String inSwimmingLane = Baggage.getUserData(KEY_IN_SL);
        if (StringUtils.hasText(inSwimmingLane) && Boolean.parseBoolean(inSwimmingLane)) {
            String tag = null;
            RouteData routeData = RouteContext.get().getRouteData();
            if (routeData != null) {
                tag = routeData.getTag();
            }
            // appId 本质上就是 appName/serviceId
            // String groupIdString = Baggage.getUserData(KEY_SLG_ID);
            // if (StringUtils.hasText(groupIdString)) {
            //     long groupId = Long.parseLong(groupIdString);
            //     List<Application> applications = governanceRepository.listApplicationBySwimmingLaneGroupTags(regionId, namespaceId, groupId, null);
            //     servers = filterServerByApplications(servers, applications);
            // }
            servers = ServerFilters.filterServerByTagAndFallbackToBase(servers, tag);
        }

        return ServerPredicate.super.filter(serviceId, servers);
    }

    private boolean matchEntryApp(String entryAppId) {
        return matchApp(entryAppId);
    }

    private boolean matchApp(String appIds) {
        if (appIds == null || appIds.isEmpty()) {
            return false;
        }
        String[] appIdArray = appIds.split(",");
        for (String appId : appIdArray) {
            if (AppInfo.getAppId().equals(appId)) {
                return true;
            }
        }
        return false;
    }

    private SwimmingLane matchSwimmingLane(List<SwimmingLaneGroup> swimmingLaneGroups) {

        List<SwimmingLaneGroup> contentMatchSwimmingLaneGroups = swimmingLaneGroups.stream().filter(g -> g.getCanaryModel() == 0).collect(Collectors.toList());
        List<SwimmingLaneGroup> ratioMatchSwimmingLaneGroups = swimmingLaneGroups.stream().filter(g -> g.getCanaryModel() == 1).collect(Collectors.toList());

        DynamicRouteRequest routeRequest = new DynamicRouteRequest(requestContextProvider);

        // 需要配置侧保证规则路由不冲突，不要团队A走了团队B的泳道组
        SwimmingLaneGroup matchSwimmingLaneGroup = null;
        SwimmingLane matchSwimmingLane = null;
        for (SwimmingLaneGroup swimmingLaneGroup : contentMatchSwimmingLaneGroups) {
            String regionId = swimmingLaneGroup.getRegionId();
            String namespaceId = swimmingLaneGroup.getNamespaceId();
            List<SwimmingLane> swimmingLanes = governanceRepository.listSwimmingLanes(regionId, namespaceId, swimmingLaneGroup.getId());
            for (SwimmingLane swimmingLane : swimmingLanes) {
                if (matchSwimmingLaneByContent(swimmingLane, routeRequest)) {
                    matchSwimmingLane = swimmingLane;
                    break;
                }
            }

            if (matchSwimmingLane != null) {
                matchSwimmingLaneGroup = swimmingLaneGroup;
                break;
            }
        }

        if (matchSwimmingLane == null) {
            for (SwimmingLaneGroup swimmingLaneGroup : ratioMatchSwimmingLaneGroups) {
                String regionId = swimmingLaneGroup.getRegionId();
                String namespaceId = swimmingLaneGroup.getNamespaceId();
                List<SwimmingLane> swimmingLanes = governanceRepository.listSwimmingLanes(regionId, namespaceId, swimmingLaneGroup.getId());
                for (SwimmingLane swimmingLane : swimmingLanes) {
                    if (matchSwimmingLaneByRate(swimmingLane, routeRequest)) {
                        matchSwimmingLane = swimmingLane;
                        break;
                    }
                }

                if (matchSwimmingLane != null) {
                    matchSwimmingLaneGroup = swimmingLaneGroup;
                    break;
                }
            }
        }

        return matchSwimmingLane;
    }

    private boolean matchSwimmingLaneByContent(SwimmingLane swimmingLane, RouteRequest routeRequest) {
        if (!swimmingLane.getEnable()) {
            return false;
        }
        if (!swimmingLane.getEnableRules()) {
            return false; // 没有启用规则，不匹配
        }
        List<EntryRule> entryRules = JSON.parseArray(swimmingLane.getEntryRules(), EntryRule.class);
        if (CollectionUtils.isEmpty(entryRules)) {
            return false; // 没有规则，不匹配
        }
        entryRules.sort(Comparator.comparingInt(EntryRule::getPriority));
        for (EntryRule entryRule : entryRules) {
            if (!pathsMatch(entryRule.getPaths(), requestContextProvider.getURI())) {
                continue;
            }
            Conditioner conditioner = new Conditioner(Condition.valueOf(entryRule.getCondition()));
            for (EntryRule.RestItem restItem : entryRule.getRestItems()) {

                String reqValue = getRequestValue(restItem, routeRequest);

                Operator operator = Operator.getByText(restItem.getOperator());

                boolean matchCond = false;
                if (operator == Operator.RAWVALUE) {
                    matchCond = rawvalueOperatorMatch(restItem, reqValue);
                } else if (operator == Operator.MOD) {
                    matchCond = modOperatorMatch(restItem, reqValue);
                } else if (operator == Operator.LIST) {
                    matchCond = listOperatorMatch(restItem, reqValue);
                }

                if (conditioner.checkAndHasFastResult(matchCond)) {
                    break;
                }
            }

            boolean result = conditioner.getResult();
            if (result) {
                return true;
            }
        }
        return false;
    }

    private boolean matchSwimmingLaneByRate(SwimmingLane swimmingLane, RouteRequest routeRequest) {
        if (!swimmingLane.getEnable()) {
            return false;
        }
        if (!swimmingLane.getEnableRules()) {
            // 没有配置ratio，忽略，默认不匹配
            return false;
        }
        // FIXME 应该综合所有的泳道组的泳道的EntryRule，进行一次权重匹配的，而不是循环多次
        List<EntryRule> entryRules = JSON.parseArray(swimmingLane.getEntryRules(), EntryRule.class);
        if (CollectionUtils.isEmpty(entryRules)) {
            return false; // 没有规则，不匹配
        }
        entryRules.sort(Comparator.comparingInt(EntryRule::getPriority));
        for (EntryRule entryRule : entryRules) {
            if (!pathsMatch(entryRule.getPaths(), requestContextProvider.getURI())) {
                continue;
            }
            EntryRule.RestItem restItem = ListWeight.choose(entryRule.getRestItems(), EntryRule.RestItem::getRate);
            if (restItem != null) {
                return true;
            }
        }
        return false;
    }

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private boolean pathsMatch(List<String> paths, URI requestUri) {

        if (CollectionUtils.isEmpty(paths)) {
            return true;
        }

        String uriPath = requestUri != null ? requestUri.getPath() : null;
        if (uriPath == null) {
            return false; // 不支持
        }

        boolean matchPath = false;
        for (String path : paths) {
            if (pathMatcher.match(path, uriPath)) {
                matchPath = true;
                break;
            }
        }
        return matchPath;
    }

    private String getRequestValue(EntryRule.RestItem restItem, RouteRequest routeRequest) {
        String name = restItem.getName();
        String reqValue = null;
        RestItemType restItemType = RestItemType.valueOf(restItem.getType());
        if (restItemType == RestItemType.PARAM) {
            reqValue = routeRequest.getParameterFirst(name);
        } else if (restItemType == RestItemType.HEADER) {
            reqValue = routeRequest.getHeaderFirst(name);
        } else if (restItemType == RestItemType.COOKIE) {
            reqValue = routeRequest.getCookieFirst(name);
        }
        return reqValue;
    }

    private boolean rawvalueOperatorMatch(EntryRule.RestItem restItem, String reqValue) {
        String value = restItem.getValue();

        Cond cond = Cond.getByText(restItem.getCond());
        // 数值走datum
        if (cond == Cond.GT || cond == Cond.GE || cond == Cond.LT || cond == Cond.LE) {
            value = restItem.getDatum();
        }

        return condMatch(cond, value, reqValue);
    }

    private boolean modOperatorMatch(EntryRule.RestItem restItem, String reqValue) {
        Cond cond = Cond.getByText(restItem.getCond());
        int divisor = restItem.getDivisor();
        if (divisor <= 0) {
            throw new IllegalArgumentException("divisor must be greater than 0");
        }
        reqValue = StringUtils.hasText(reqValue) ? String.valueOf(reqValue.hashCode() % divisor) : reqValue;
        String value = String.valueOf(restItem.getRemainder());
        return condMatch(cond, value, reqValue);
    }

    private boolean listOperatorMatch(EntryRule.RestItem restItem, String reqValue) {
        List<String> listValue = restItem.getNameList();
        return !CollectionUtils.isEmpty(listValue) && listValue.contains(reqValue);
    }

    private boolean condMatch(Cond cond, String value, String reqValue) {
        if (cond == Cond.EQ) {
            return Objects.equals(reqValue, value);
        } else if (cond == Cond.GE) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 >= v2);
        } else if (cond == Cond.LE) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 <= v2);
        } else if (cond == Cond.GT) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 > v2);
        } else if (cond == Cond.LT) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 < v2);
        }
        throw new UnsupportedOperationException(cond.name());
        // return false;
    }

    private SwimmingLaneGroup findSwimmingLaneGroup(SwimmingLane swimmingLane, List<SwimmingLaneGroup> swimmingLaneGroups) {
        if (swimmingLane == null) {
            return null;
        }
        Map<Long, SwimmingLaneGroup> swimmingLaneGroupMap = swimmingLaneGroups.stream().collect(Collectors.toMap(SwimmingLaneGroup::getId, Function.identity()));
        SwimmingLaneGroup swimmingLaneGroup = swimmingLaneGroupMap.get(swimmingLane.getGroupId());
        if (swimmingLaneGroup == null) {
            throw new IllegalStateException("SwimmingLaneGroup not found: " + swimmingLane.getGroupId());
        }
        return swimmingLaneGroup;
    }

    private List<Server> filterServerByAppIds(List<Server> servers, String appIds) {
        List<Server> matchedServers = new ArrayList<>();
        String[] appIdArray = appIds.split(",");
        for (Server server : servers) {
            boolean match = false;
            String serverAppId = server.getMetadata().get(AppInfo.KEY_APP_ID);
            for (String appId : appIdArray) {
                if (appId.equals(serverAppId)) {
                    match = true;
                    break;
                }
            }
            if (match) {
                matchedServers.add(server);
            }
        }

        return matchedServers;
    }

    private List<Server> filterServerByApplications(List<Server> servers, List<Application> applications) {
        List<String> appIds = applications.stream().map(Application::getId).collect(Collectors.toList());
        List<Server> matchedServers = new ArrayList<>();
        for (Server server : servers) {
            boolean match = false;
            String serverAppId = server.getMetadata().get(AppInfo.KEY_APP_ID);
            for (String appId : appIds) {
                if (appId.equals(serverAppId)) {
                    match = true;
                    break;
                }
            }
            if (match) {
                matchedServers.add(server);
            }
        }

        return matchedServers;
    }

}
