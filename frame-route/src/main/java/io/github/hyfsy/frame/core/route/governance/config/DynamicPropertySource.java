
package io.github.hyfsy.frame.core.route.governance.config;

import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.PropertySource;

public class DynamicPropertySource<T> extends EnumerablePropertySource<T> {

    private PropertySource<T> delegate;

    public DynamicPropertySource() {
        super("DYNAMIC");
    }

    public String getName() {
        return delegate.getName();
    }

    public T getSource() {
        return delegate.getSource();
    }

    public boolean containsProperty(String name) {
        return delegate.containsProperty(name);
    }

    @Override
    public String[] getPropertyNames() {
        if (delegate instanceof EnumerablePropertySource) {
            return ((EnumerablePropertySource<T>) delegate).getPropertyNames();
        }
        return new String[0];
    }

    @Override
    public Object getProperty(String name) {
        return delegate.getProperty(name);
    }

    @Override
    public boolean equals(Object other) {
        return delegate.equals(other);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

    public PropertySource<T> getDelegate() {
        return delegate;
    }

    public void setDelegate(PropertySource<T> delegate) {
        this.delegate = delegate;
    }
}
