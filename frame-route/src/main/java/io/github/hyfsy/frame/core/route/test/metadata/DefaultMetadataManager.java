
package io.github.hyfsy.frame.core.route.test.metadata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

public class DefaultMetadataManager implements MetadataManager, ApplicationEventPublisherAware {

    private final Map<String, String> annotationMap = new ConcurrentHashMap<>();
    private final Map<String, String> labelMap = new ConcurrentHashMap<>();
    private final Map<String, String> metadataMap = new ConcurrentHashMap<>();

    protected ApplicationEventPublisher eventPublisher;

    @Override
    public String getAnnotation(String name) {
        return annotationMap.get(name);
    }

    @Override
    public Map<String, String> getAnnotationMap() {
        return annotationMap;
    }

    @Override
    public void putAnnotation(String name, String value) {
        annotationMap.put(name, value);
        eventPublisher.publishEvent(new AnnotationUpdatedEvent(name));
    }

    @Override
    public void removeAnnotation(String name) {
        eventPublisher.publishEvent(new AnnotationUpdatedEvent(name));
        annotationMap.remove(name);
    }

    @Override
    public String getLabel(String name) {
        return labelMap.get(name);
    }

    @Override
    public Map<String, String> getLabelMap() {
        return labelMap;
    }

    @Override
    public void putLabel(String name, String value) {
        labelMap.put(name, value);
        eventPublisher.publishEvent(new LabelUpdatedEvent(name));
    }

    @Override
    public void removeLabel(String name) {
        labelMap.remove(name);
        eventPublisher.publishEvent(new LabelUpdatedEvent(name));
    }

    @Override
    public String getMetadata(String name) {
        return metadataMap.get(name);
    }

    @Override
    public Map<String, String> getMetadataMap() {
        return metadataMap;
    }

    @Override
    public void putMetadata(String name, String value) {
        metadataMap.put(name, value);
        eventPublisher.publishEvent(new MetadataUpdatedEvent(name));
    }

    @Override
    public void removeMetadata(String name) {
        metadataMap.remove(name);
        eventPublisher.publishEvent(new MetadataUpdatedEvent(name));
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.eventPublisher = applicationEventPublisher;
    }
}
