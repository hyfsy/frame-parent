
package io.github.hyfsy.frame.core.route;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import io.github.hyfsy.frame.core.route.discovery.MetadataKey;

public class RouteEnv implements ApplicationContextAware {

    private static ApplicationContext context;
    private static ServiceMetadata serviceMetadata;
    private static String appName;

    public static String getLocalTag() {
        if (serviceMetadata == null) {
            return null;
        }
        return serviceMetadata.getMetadata(RouteConstant.TAG);
    }

    public static String getLocalAppId() {
        if (serviceMetadata == null) {
            return null;
        }
        String appId = serviceMetadata.getMetadata(MetadataKey.APP_ID);
        return appName + ":" + ((appId == null) ? "" : appId);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
        this.serviceMetadata = applicationContext.getBean(ServiceMetadata.class);
        this.appName = applicationContext.getEnvironment().getProperty("spring.application.name");
    }
}
