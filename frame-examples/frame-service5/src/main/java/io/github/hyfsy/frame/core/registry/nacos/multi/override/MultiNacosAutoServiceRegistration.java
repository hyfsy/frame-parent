
package io.github.hyfsy.frame.core.registry.nacos.multi.override;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.springframework.beans.BeansException;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.cloud.client.serviceregistry.AutoServiceRegistrationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.util.CollectionUtils;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.registry.NacosAutoServiceRegistration;
import com.alibaba.cloud.nacos.registry.NacosRegistration;
import com.alibaba.cloud.nacos.registry.NacosServiceRegistry;

public class MultiNacosAutoServiceRegistration
    implements ApplicationContextAware, ApplicationListener<WebServerInitializedEvent> {

    private final List<NacosAutoServiceRegistration> nacosAutoServiceRegistrations = new ArrayList<>();

    private final AutoServiceRegistrationProperties autoServiceRegistrationProperties;
    private final List<NacosDiscoveryProperties> properties;

    private ApplicationContext context;

    public MultiNacosAutoServiceRegistration(AutoServiceRegistrationProperties autoServiceRegistrationProperties,
        List<NacosDiscoveryProperties> properties) {
        this.autoServiceRegistrationProperties = autoServiceRegistrationProperties;
        this.properties = properties;
    }

    @PostConstruct
    public void init() {

        if (!CollectionUtils.isEmpty(properties)) {
            for (NacosDiscoveryProperties nacosDiscoveryProperties : properties) {
                NacosRegistration nacosRegistration = new NacosRegistration(nacosDiscoveryProperties, context);
                NacosServiceRegistry nacosServiceRegistry = new NacosServiceRegistry(nacosDiscoveryProperties);
                nacosServiceRegistry.register(nacosRegistration);
                NacosAutoServiceRegistration nacosAutoServiceRegistration = new NacosAutoServiceRegistration(
                        nacosServiceRegistry, autoServiceRegistrationProperties, nacosRegistration);
                nacosAutoServiceRegistration.setApplicationContext(context);
                nacosAutoServiceRegistrations.add(nacosAutoServiceRegistration);
            }
        }

    }

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        // start
        for (NacosAutoServiceRegistration nacosAutoServiceRegistration : nacosAutoServiceRegistrations) {
            nacosAutoServiceRegistration.onApplicationEvent(event);
        }
    }

    @PreDestroy
    public void destroy() {
        // stop
        for (NacosAutoServiceRegistration nacosAutoServiceRegistration : nacosAutoServiceRegistrations) {
            nacosAutoServiceRegistration.destroy();
        }
        nacosAutoServiceRegistrations.clear();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }
}
