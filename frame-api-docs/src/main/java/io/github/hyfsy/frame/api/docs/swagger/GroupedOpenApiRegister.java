

package io.github.hyfsy.frame.api.docs.swagger;

import java.util.List;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.SingletonBeanRegistry;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;

/**
 * 注册所有服务的api组
 *
 * @author hyf
 * @since 1.0.0
 */
public class GroupedOpenApiRegister implements BeanFactoryAware, InitializingBean {

    private final ServiceNameListProvider serviceNameListProvider;

    @Nullable
    private SingletonBeanRegistry singletonBeanRegistry;

    public GroupedOpenApiRegister(ServiceNameListProvider serviceNameListProvider) {
        this.serviceNameListProvider = serviceNameListProvider;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        if (beanFactory instanceof SingletonBeanRegistry) {
            this.singletonBeanRegistry = (SingletonBeanRegistry) beanFactory;
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        List<String> groupList = serviceNameListProvider.getWithoutSelf();
        registerGroupedOpenApi(singletonBeanRegistry, groupList);
    }

    private void registerGroupedOpenApi(SingletonBeanRegistry singletonBeanRegistry, List<String> groupList) {
        if (singletonBeanRegistry == null) {
            return;
        }

        if (CollectionUtils.isEmpty(groupList)) {
            return;
        }

        for (String group : groupList) {
            GroupedOpenApi groupedOpenApi = GroupedOpenApi.builder().group(group)
                    .pathsToMatch(OpenApiConstant.API_DOCS_MATCH_PATH).build();
            singletonBeanRegistry.registerSingleton(GroupedOpenApi.class.getName() + "_" + group, groupedOpenApi);
        }
    }
}
