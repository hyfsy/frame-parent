package io.github.hyfsy.frame.core.route.shadow.cache.spring;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import org.springframework.cache.Cache;

import java.io.Serializable;
import java.util.Objects;
import java.util.concurrent.Callable;

public class ShadowCache implements Cache {

    private Cache delegate;

    public ShadowCache(Cache delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getName() {
        return delegate.getName();
    }

    @Override
    public Object getNativeCache() {
        // TODO not support
        // throw new UnsupportedOperationException("getNativeCache in shadow cache");
        return delegate.getNativeCache();
    }

    @Override
    public ValueWrapper get(Object key) {
        key = shadowKey(key);
        return delegate.get(key);
    }

    @Override
    public <T> T get(Object key, Class<T> type) {
        key = shadowKey(key);
        return delegate.get(key, type);
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
        key = shadowKey(key);
        return delegate.get(key, valueLoader);
    }

    @Override
    public void put(Object key, Object value) {
        key = shadowKey(key);
        delegate.put(key, value);
    }

    @Override
    public ValueWrapper putIfAbsent(Object key, Object value) {
        key = shadowKey(key);
        return delegate.putIfAbsent(key, value);
    }

    @Override
    public void evict(Object key) {
        key = shadowKey(key);
        delegate.evict(key);
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    private Object shadowKey(Object key) {
        if (key instanceof ShadowKey) {
            return key;
        }
        if (key instanceof String) {
            String k = (String) key;
            if (!ShadowConstants.isShadowPrefix(k)) {
                k = ShadowConstants.addShadowPrefix(k);
            }
            return k;
        }
        // 有些cache不支持byte[]或char[]，如ConcurrentMapCache
        else if (ShadowConstants.shadowSpringCacheSupportByteArrayAndCharArray && key instanceof byte[]) {
            String k = new String((byte[]) key);
            if (!ShadowConstants.isShadowPrefix(k)) {
                k = ShadowConstants.addShadowPrefix(k);
            }
            return k.getBytes();
        }
        else if (ShadowConstants.shadowSpringCacheSupportByteArrayAndCharArray && key instanceof char[]) {
            String k = new String((char[]) key);
            if (!ShadowConstants.isShadowPrefix(k)) {
                k = ShadowConstants.addShadowPrefix(k);
            }
            return k.toCharArray();
        }
        else {
            return new ShadowKey(key);
        }
    }

    private static class ShadowKey implements Serializable {

        private final static long serialVersionUID = 1L;

        private final Object key;

        public ShadowKey(Object key) {
            this.key = key;
        }

        public Object getKey() {
            return key;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ShadowKey shadowKey = (ShadowKey) o;
            return Objects.equals(this.key, shadowKey.key);
        }

        @Override
        public int hashCode() {
            return key == null ? 0 : key.hashCode();
        }

        @Override
        public String toString() {
            return key == null ? null : key.toString();
        }
    }
}
