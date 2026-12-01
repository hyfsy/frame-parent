package io.github.hyfsy.frame.examples.service.dep;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.TransmissionHeadersProvider;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.GovernanceRepository;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.TagRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Application;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Namespace;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.Region;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.entity.TagPolicy;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Condition;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Operator;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.RestItemType;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.TriggerPolicy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
public class AccountGovernanceConfigurationV2 {

    private static final String ACCOUNT = "account";
    private static final String HEADER_ACCOUNT_TAG = "X-Account";
    private static final String HEADER_ACCOUNT = "X-User-Account";

    @Bean
    public AccountTransmissionHeadersProvider accountTransmissionHeadersProvider() {
        return new AccountTransmissionHeadersProvider();
    }

    @Bean
    public AccountGovernanceConfigInitializer accountGovernanceConfigInitializer() {
        return new AccountGovernanceConfigInitializer();
    }

    public static class AccountTransmissionHeadersProvider implements TransmissionHeadersProvider {

        @Override
        public List<String> getTransmissionHeaders() {
            return Arrays.asList(HEADER_ACCOUNT_TAG, HEADER_ACCOUNT);
        }

        @Override
        public List<String> getTransmissionCookies() {
            return Arrays.asList(ACCOUNT);
        }
    }

    public static class AccountGovernanceConfigInitializer implements InitializingBean {

        @Autowired(required = false)
        private GovernanceRepository governanceRepository;

        @SpringApplicationName
        private String appName;

        @Resource
        private ServiceMetadata serviceMetadata;

        @Override
        public void afterPropertiesSet() throws Exception {

            // not enabled
            if (governanceRepository == null) {
                return;
            }

            String tag = serviceMetadata.getMetadata(RouteConstant.TAG);
            String account = serviceMetadata.getMetadata(ACCOUNT);
            if (!StringUtils.hasText(tag) && !StringUtils.hasText(account)) {
                return;
            }
            if (!StringUtils.hasText(tag)) {
                List<String> accounts = new ArrayList<>(StringUtils.commaDelimitedListToSet(account));
                if (CollectionUtils.isEmpty(accounts)) {
                    return;
                } else {
                    tag = accounts.get(0);
                }
            } else if (!StringUtils.hasText(account)) {
                account = tag;
            }

            String regionId = serviceMetadata.getMetadata("region", "default");
            String namespaceId = serviceMetadata.getMetadata("namespace", "DEFAULT");

            List<Region> regions = governanceRepository.listRegions();
            if (regions.stream().noneMatch(r -> regionId.equals(r.getId()))) {
                governanceRepository.createRegion(regionId);
            }

            List<Namespace> namespaces = governanceRepository.listNamespaces(regionId, namespaceId, null);
            Namespace namespace = namespaces.stream().filter(n -> namespaceId.equals(n.getName())).findFirst().orElse(null);
            if (namespace == null) {
                namespace = new Namespace();
                namespace.setName(namespaceId);
                governanceRepository.createOrUpdateNamespace(regionId, namespace);
            }

            List<Application> applications =
                    governanceRepository.listApplication(regionId, namespaceId, appName, null, null, null, null);
            Application application =
                    applications.stream().filter(a -> appName.equals(a.getName())).findFirst().orElse(null);
            if (application == null) {
                application = new Application();
                application.setName(appName);
                governanceRepository.createOrUpdateApplication(regionId, namespaceId, application);
            }

            List<TagPolicy> tagPolicies = governanceRepository.listTagPolicies(regionId, namespaceId, null, appName);
            TagPolicy tagPolicy = CollectionUtils.isEmpty(tagPolicies) ? null : tagPolicies.get(0);
            if (tagPolicy == null) {
                tagPolicy = new TagPolicy();
                tagPolicy.setAppName(appName);
                List<TagRule> tagRules = new ArrayList<>();
                tagPolicy.setRules(JSON.toJSONString(tagRules));
                tagPolicy.setEnable(true);
                tagPolicy.setRate(0);
                governanceRepository.createOrUpdateTagPolicy(regionId, namespaceId, tagPolicy);
            }
            List<String> accounts = new ArrayList<>(StringUtils.commaDelimitedListToSet(account));
            List<TagRule> tagRules = JSON.parseArray(tagPolicy.getRules(), TagRule.class);
            // 先删除跟本地account相关的规则
            boolean needUpdateTagRules = false;
            needUpdateTagRules |= removeRulesByAccount(tagRules, tag, accounts);
            needUpdateTagRules |= stripExistedAccounts(tagRules, tag, accounts);

            TagRule currentTagRule = findCurrentTagRule(tagRules, tag);
            if (currentTagRule == null) {
                TagRule tagRule = new TagRule();
                tagRule.setName(tag);
                tagRule.setTag(tag);
                tagRule.setStatus(1);
                tagRule.setRate(0);
                tagRule.setRemove(false);
                tagRule.setEnabled(true);
                tagRules.add(tagRule);
                currentTagRule = tagRule;
                needUpdateTagRules = true;
            }

            List<TagRule.SpringCloudRule> springcloud = currentTagRule.getRules().getSpringcloud();
            if (CollectionUtils.isEmpty(springcloud)) {
                TagRule.SpringCloudRule springCloudRule = new TagRule.SpringCloudRule();
                springCloudRule.setCondition(Condition.ANY.getText());
                springCloudRule.setTriggerPolicy(TriggerPolicy.CONTENT.name());
                springCloudRule.setEnable(true);
                currentTagRule.getRules().getSpringcloud().add(springCloudRule);
                needUpdateTagRules = true;
            }

            TagRule.SpringCloudRule springCloudRule = springcloud.get(0);

            TagRule.SpringCloudRule.RestItem restItem1 = springCloudRule.getRestItems().stream().filter(r -> HEADER_ACCOUNT.equals(r.getName())).findFirst().orElse(null);
            if (restItem1 == null) {
                restItem1 = new TagRule.SpringCloudRule.RestItem();
                restItem1.setType(RestItemType.HEADER.name());
                restItem1.setName(HEADER_ACCOUNT);
                restItem1.setOperator(Operator.LIST.getText());
                restItem1.setNameList(accounts);
                springCloudRule.getRestItems().add(restItem1);
                needUpdateTagRules = true;
            }
            else if (!restItem1.getNameList().containsAll(accounts)) {
                restItem1.setNameList(accounts);
                needUpdateTagRules = true;
            }

            TagRule.SpringCloudRule.RestItem restItem2 = springCloudRule.getRestItems().stream().filter(r -> ACCOUNT.equals(r.getName())).findFirst().orElse(null);
            if (restItem2 == null) {
                restItem2 = new TagRule.SpringCloudRule.RestItem();
                restItem2.setType(RestItemType.COOKIE.name());
                restItem2.setName(ACCOUNT);
                restItem2.setOperator(Operator.LIST.getText());
                restItem2.setNameList(accounts);
                springCloudRule.getRestItems().add(restItem2);
                needUpdateTagRules = true;
            }
            else if (!restItem2.getNameList().containsAll(accounts)) {
                restItem2.setNameList(accounts);
                needUpdateTagRules = true;
            }

            TagRule.SpringCloudRule.RestItem restItem3 = springCloudRule.getRestItems().stream().filter(r -> HEADER_ACCOUNT_TAG.equals(r.getName())).findFirst().orElse(null);
            if (restItem3 == null) {
                restItem3 = new TagRule.SpringCloudRule.RestItem();
                restItem3.setType(RestItemType.HEADER.name());
                restItem3.setName(HEADER_ACCOUNT_TAG);
                restItem3.setOperator(Operator.LIST.getText());
                restItem3.setNameList(accounts);
                springCloudRule.getRestItems().add(restItem3);
                needUpdateTagRules = true;
            }
            else if (!restItem3.getNameList().containsAll(accounts)) {
                restItem3.setNameList(accounts);
                needUpdateTagRules = true;
            }

            if (needUpdateTagRules) {
                tagPolicy.setRules(JSON.toJSONString(tagRules));
                governanceRepository.createOrUpdateTagPolicy(regionId, namespaceId, tagPolicy);
            }
        }

        private boolean removeRulesByAccount(List<TagRule> tagRules, String tag, List<String> accounts) {
            return tagRules.removeIf(t -> {
                for (String acc : accounts) {
                    if (!t.getTag().equals(tag) && t.getTag().equals(acc)) {
                        return true;
                    }
                }
                return false;
            });
        }

        private boolean stripExistedAccounts(List<TagRule> tagRules, String excludeTag, List<String> accounts) {
            boolean changed = false;
            for (TagRule tagRule : tagRules) {
                if (excludeTag.equals(tagRule.getTag())) {
                    continue;
                }
                List<TagRule.SpringCloudRule> springcloud = tagRule.getRules().getSpringcloud();
                for (TagRule.SpringCloudRule springCloudRule : springcloud) {
                    for (TagRule.SpringCloudRule.RestItem restItem : springCloudRule.getRestItems()) {
                        if (HEADER_ACCOUNT.equals(restItem.getName())
                                || ACCOUNT.equals(restItem.getName())
                                || HEADER_ACCOUNT_TAG.equals(restItem.getName())
                        ) {
                            List<String> nameList = restItem.getNameList();
                            if (!CollectionUtils.isEmpty(nameList)) {
                                changed |= nameList.removeAll(accounts);
                            }
                        }
                    }
                }
            }

            return changed;
        }

        private TagRule findCurrentTagRule(List<TagRule> tagRules, String tag) {
            TagRule currentTagRule = null;
            for (TagRule tagRule : tagRules) {
                if (tagRule.getTag().equals(tag)) {
                    currentTagRule = tagRule;
                    break;
                }
            }
            return currentTagRule;
        }

    }
}
