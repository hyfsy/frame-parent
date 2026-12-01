

package io.github.hyfsy.frame.api.docs.swagger;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.cloud.client.discovery.DiscoveryClient;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;

/**
 * @author hyf
 * @since 1.0.0
 */
public class DefaultServiceNameListProvider implements ServiceNameListProvider {

    @Resource
    private DiscoveryClient discoveryClient;

    @SpringApplicationName
    private String name;

    @Override
    public List<String> get() {
        return discoveryClient.getServices();
    }

    @Override
    public List<String> getWithoutSelf() {
        List<String> services = get();
        services.remove(name); // 网关会自己注册，此处移除自己
        return services;
    }
}
