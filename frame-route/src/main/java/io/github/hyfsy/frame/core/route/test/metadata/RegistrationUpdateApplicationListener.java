
package io.github.hyfsy.frame.core.route.test.metadata;

import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.cloud.client.serviceregistry.ServiceRegistry;
import org.springframework.context.ApplicationListener;
import org.springframework.lang.Nullable;

public class RegistrationUpdateApplicationListener implements ApplicationListener<MetadataUpdatedEvent> {

    @Nullable
    private final ServiceRegistry<Registration> serviceRegistry;
    @Nullable
    private final AbstractAutoServiceRegistration<Registration> autoServiceRegistration;

    public RegistrationUpdateApplicationListener(@Nullable ServiceRegistry<Registration> serviceRegistry,
        @Nullable AbstractAutoServiceRegistration<Registration> autoServiceRegistration) {
        this.serviceRegistry = serviceRegistry;
        this.autoServiceRegistration = autoServiceRegistration;
    }

    @Override
    public void onApplicationEvent(MetadataUpdatedEvent event) {
        Object source = event.getSource();
        if (source instanceof Registration) {
            Registration registration = (Registration)source;
            if (autoServiceRegistration != null && serviceRegistry != null) {
                if (autoServiceRegistration.isRunning()) {
                    // nacos注册即更新
                    // eureka无效，定时自动同步
                    serviceRegistry.register(registration);
                }
            }
        }
    }
}
