
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.TagRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.DynamicRouteRequest;
import io.github.hyfsy.frame.common.concurrent.Baggage;
import io.github.hyfsy.frame.core.route.*;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.TagPolicy;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.*;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;

public class TagRouteServerPredicate implements ServerPredicate {

    public static final String KEY_KEEP_TRANSFER = "X-TR-KT";

    @Resource
    private GovernanceRepository governanceRepository;

    @Resource
    private RequestContextProvider requestContextProvider;

    private final TagRuleMatcher tagRuleMatcher     = new TagRuleMatcher();
    private final TagRule        defaultBaseTagRule = baseTagRule();

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {

        if (inSwimmingLane()) {
            return servers;
        }

        if (hasKeepTransferTag()) {
            return filterServerByKeepTransferTag(servers);
        }

        List<TagRule> tagRules = getAvailableTagRules(serviceId);
        if (CollectionUtils.isEmpty(tagRules)) {
            // 没配置标签规则，不做任何处理，基线兜底
            List<Server> filteredServers = ServerFilters.filterServerByBase(servers);
            return filteredServers;
        }

        TagRule matchedTagRule = matchTagRule(tagRules);

        // MSE choose必定会有一个，这边兼容_base不在配置里的情况，走下面的兜底
        if (matchedTagRule == null) {
            matchedTagRule = ListWeight.choose(tagRules, TagRule::getRate);
        }

        // 兜底
        if (matchedTagRule == null) {
            matchedTagRule = getBaseTagRule(tagRules);
        }

        String tag = matchedTagRule.getTag();

        List<Server> filteredServers = ServerFilters.filterServerByTag(servers, tag);

        // 兜底
        if (filteredServers.isEmpty()) {
            filteredServers = ServerFilters.filterServerByBase(servers);
            matchedTagRule = getBaseTagRule(tagRules);
        }

        Baggage.putAttachment(TagRule.class.getName(), matchedTagRule);
        if (!matchedTagRule.isRemove()) {
            RouteDataBinder.getRouteData().setTag(matchedTagRule.getTag());
            // Baggage.putUserData(KEY_TAG, matchedTagRule.getTag());
            Baggage.putUserData(KEY_KEEP_TRANSFER, String.valueOf(matchedTagRule.isRemove()));
        }

        return filteredServers;
    }

    private boolean hasKeepTransferTag() {
        String tagRuleKeepTransfer = Baggage.getUserData(KEY_KEEP_TRANSFER);
        return StringUtils.hasText(tagRuleKeepTransfer) && Boolean.parseBoolean(tagRuleKeepTransfer);
    }

    private List<Server> filterServerByKeepTransferTag(List<Server> servers) {
        String downstreamTag = null;
        RouteData routeData = RouteContext.get().getRouteData();
        if (routeData != null) {
            downstreamTag = routeData.getTag();
        }
        // String downstreamTag = Baggage.getUserData(KEY_TAG);
        return ServerFilters.filterServerByTagAndFallbackToBase(servers, downstreamTag);
    }

    private List<TagRule> getAvailableTagRules(String serviceId) {

        String regionId = AppInfo.getRegionId();
        String namespaceId = AppInfo.getNamespaceId();
        String source = AppInfo.getSource();

        List<TagPolicy> tagPolicies = governanceRepository.listTagPolicies(regionId, namespaceId, source, serviceId);
        if (CollectionUtils.isEmpty(tagPolicies)) {
            return null;
        }

        TagPolicy tagPolicy = tagPolicies.get(0);
        if (!tagPolicy.getEnable()) {
            return null;
        }

        String rules = tagPolicy.getRules();
        if (!StringUtils.hasText(rules)) {
            return null;
        }

        List<TagRule> tagRules = JSON.parseArray(rules, TagRule.class);
        if (!CollectionUtils.isEmpty(tagRules)) {
            tagRules.removeIf(r -> r.getStatus() == 0 || !r.isEnabled());
        }

        return tagRules;
    }

    private TagRule matchTagRule(List<TagRule> tagRules) {

        DynamicRouteRequest routeRequest = new DynamicRouteRequest(requestContextProvider);

        TagRule matchedTagRule = null;
        for (TagRule tagRule : tagRules) {
            if (tagRuleMatcher.match(tagRule, routeRequest)) {
                matchedTagRule = tagRule;
                break;
            }
        }
        return matchedTagRule;
    }

    private TagRule getBaseTagRule(List<TagRule> tagRules) {
        for (TagRule tagRule : tagRules) {
            if (TagConstants.isBaseTag(tagRule.getTag())) {
                return tagRule;
            }
        }
        // fallback default
        return defaultBaseTagRule;
    }

    private TagRule baseTagRule() {
        TagRule tagRule = new TagRule();
        tagRule.setId(Long.MAX_VALUE);
        tagRule.setName(TagConstants.BASE);
        tagRule.setTag(TagConstants.BASE);
        tagRule.setStatus(1);
        tagRule.setRate(100);
        tagRule.setRemove(true);
        tagRule.setEnabled(true);
        tagRule.setRules(null);
        return tagRule;
    }

    private boolean inSwimmingLane() {
        String inSwimmingLane = Baggage.getUserData(SwimmingLaneGroupServerPredicate.KEY_IN_SL);
        return StringUtils.hasText(inSwimmingLane) && Boolean.parseBoolean(inSwimmingLane);
    }

}
