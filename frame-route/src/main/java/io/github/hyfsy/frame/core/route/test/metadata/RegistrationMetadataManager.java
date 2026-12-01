
package io.github.hyfsy.frame.core.route.test.metadata;

import java.util.HashMap;
import java.util.Map;

import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.lang.Nullable;

public class RegistrationMetadataManager extends DefaultMetadataManager {

    public static final String ANNOTATIONS_PREFIX = "annotations.";
    public static final String LABELS_PREFIX = "labels.";

    @Nullable
    private final Registration registration;

    public RegistrationMetadataManager(@Nullable Registration registration) {
        this.registration = registration;
    }

    @Override
    public String getAnnotation(String name) {
        return getMetadata(ANNOTATIONS_PREFIX + name);
    }

    @Override
    public Map<String, String> getAnnotationMap() {
        Map<String, String> annotationMap = new HashMap<>();
        getMetadataMap().forEach((k, v) -> {
            if (k.startsWith(ANNOTATIONS_PREFIX)) {
                annotationMap.put(k, v);
            }
        });
        return annotationMap;
    }

    @Override
    public void putAnnotation(String name, String value) {
        putMetadata(ANNOTATIONS_PREFIX + name, value);
    }

    @Override
    public void removeAnnotation(String name) {
        removeMetadata(ANNOTATIONS_PREFIX + name);
    }

    @Override
    public String getLabel(String name) {
        return getMetadata(LABELS_PREFIX + name);
    }

    @Override
    public Map<String, String> getLabelMap() {
        Map<String, String> labelsMap = new HashMap<>();
        getMetadataMap().forEach((k, v) -> {
            if (k.startsWith(LABELS_PREFIX)) {
                labelsMap.put(k, v);
            }
        });
        return labelsMap;
    }

    @Override
    public void putLabel(String name, String value) {
        putMetadata(LABELS_PREFIX + name, value);
    }

    @Override
    public void removeLabel(String name) {
        removeMetadata(LABELS_PREFIX + name);
    }

    @Override
    public String getMetadata(String name) {
        if (registration == null) {
            return super.getMetadata(name);
        } else {
            return registration.getMetadata().get(name);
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
    public void putMetadata(String name, String value) {
        if (registration == null) {
            super.putMetadata(name, value);
        } else {
            registration.getMetadata().put(name, value);
            eventPublisher.publishEvent(new MetadataUpdatedEvent(registration));
        }
    }

    @Override
    public void removeMetadata(String name) {
        if (registration == null) {
            super.removeMetadata(name);
        } else {
            registration.getMetadata().remove(name);
            eventPublisher.publishEvent(new MetadataUpdatedEvent(registration));
        }
    }
}
