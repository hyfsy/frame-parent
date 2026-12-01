
package io.github.hyfsy.frame.plugin.spring;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PluginSpecification implements NamedContextFactory.Specification {

    private String name;

    private final List<Class<?>> configurations = new ArrayList<>();

    // public PluginSpecification() {}

    public PluginSpecification(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Class<?>[] getConfiguration() {
        return configurations.toArray(new Class[0]);
    }

    public List<Class<?>> getConfigurations() {
        return configurations;
    }

    public void addConfigurations(List<Class<?>> configurations) {
        this.configurations.addAll(configurations);
    }

    public void addConfiguration(Class<?> configuration) {
        this.configurations.add(configuration);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        PluginSpecification that = (PluginSpecification)o;
        return Objects.equals(name, that.name) && Objects.equals(configurations, that.configurations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, configurations);
    }

    @Override
    public String toString() {
        return new StringBuilder("PluginSpecification{").append("name='").append(name).append("', ")
            .append("configuration=").append(configurations).append("}").toString();
    }

}
