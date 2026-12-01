
package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.Map;

import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.lang.Nullable;

public class RegistrationServiceMetadata extends DefaultServiceMetadata {

    @Nullable
    private final Registration registration;

    public RegistrationServiceMetadata(Registration registration) {
        this.registration = registration;
    }

    @Override
    public String getMetadata(String key) {
        if (registration == null) {
            return super.getMetadata(key);
        } else {
            return registration.getMetadata().get(key);
        }
    }

    @Override
    public Map<String, String> getMetadataMap() {
        if (registration == null) {
            return super.getMetadataMap();
        } else {
            return registration.getMetadata();
        }
    }

    @Override
    public void putMetadata(String key, String value) {
        if (registration == null) {
            super.putMetadata(key, value);
        } else {
            registration.getMetadata().put(key, value);
        }
    }

    @Override
    public void removeMetadata(String key) {
        if (registration == null) {
            super.removeMetadata(key);
        } else {
            registration.getMetadata().remove(key);
        }
    }
}
