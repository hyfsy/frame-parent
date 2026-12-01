
package io.github.hyfsy.frame.plugin.spring;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PluginPackageContext extends NamedContextFactory<PluginSpecification> {

    private final Map<String, PluginSpecification> cacheConfigurations = new ConcurrentHashMap<>();

    // packageURL -> ctx
    private Map<String, AnnotationConfigApplicationContext> contexts = new ConcurrentHashMap<>();

    public PluginPackageContext() {
        super(PluginDefaultConfiguration.class, "plugin", "plugin.package.name");
    }

    public Set<String> getContextNames() {
        return new HashSet<>(contexts.keySet());
    }

    @Override
    public void destroy() {
        Collection<AnnotationConfigApplicationContext> values = this.contexts.values();
        for (AnnotationConfigApplicationContext context : values) {
            // This can fail, but it never throws an exception (you see stack traces
            // logged as WARN).
            context.close();
        }
        this.contexts.clear();
    }

    @Override
    public /* expose */ AnnotationConfigApplicationContext getContext(String name) {
        // return super.getContext(name);
        if (!this.contexts.containsKey(name)) {
            synchronized (this.contexts) {
                if (!this.contexts.containsKey(name)) {
                    this.contexts.put(name, createContext(name));
                }
            }
        }
        return this.contexts.get(name);
    }

    @Override
    public void setConfigurations(List<PluginSpecification> configurations) {
        super.setConfigurations(configurations);
        for (PluginSpecification client : configurations) {
            this.cacheConfigurations.put(client.getName(), client);
        }
    }

    public PluginSpecification getConfiguration(String name) {
        return this.cacheConfigurations.get(name);
    }

    public void addConfiguration(PluginSpecification specification) {
        this.setConfigurations(Collections.singletonList(specification));
    }

    public void removeConfiguration(String name) {
        PluginSpecification specification = new PluginSpecification(name); // 空configurations
        setConfigurations(Collections.singletonList(specification));
    }

    public void destroyContext(String name) {
        removeConfiguration(name);
        AnnotationConfigApplicationContext context = contexts.remove(name);
        if (context != null) {
            context.close();
        }
    }
}
