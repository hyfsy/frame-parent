

package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.Map;

import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.lang.Nullable;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class RegistrationDiscoveryMetadataInitializer extends DefaultDiscoveryMetadataInitializer {

    @Nullable
    private final Registration registration;
    @Nullable
    private final AbstractAutoServiceRegistration<Registration> autoServiceRegistration;

    public RegistrationDiscoveryMetadataInitializer(Registration registration,
        AbstractAutoServiceRegistration<Registration> autoServiceRegistration) {
        this.registration = registration;
        this.autoServiceRegistration = autoServiceRegistration;
    }

    @Override
    public Map<String, String> initiateMetadataMap() {
        // 添加自定义metadata后再调用用户的注册功能
        if (registration != null) {
            getMetadata().putAll(registration.getMetadata());
        }
        Map<String, String> metadata = super.initiateMetadataMap();
        if (registration != null) {
            registration.getMetadata().putAll(metadata);
        }

        // 默认在tomcat启动完毕后会自动进行注册，此处防止被用户自定义的方式提前注册了
        if (autoServiceRegistration != null && autoServiceRegistration.isRunning()) {
            autoServiceRegistration.stop();
            autoServiceRegistration.start();
        }

        return metadata;
    }

}
