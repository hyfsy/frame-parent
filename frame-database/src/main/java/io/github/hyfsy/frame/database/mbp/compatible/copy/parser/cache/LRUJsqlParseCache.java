
package io.github.hyfsy.frame.database.mbp.compatible.copy.parser.cache;

import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUJsqlParseCache implements JsqlParseCache {

    private final LRUCache<String, Object> cache;

    public LRUJsqlParseCache(int size) {
        this.cache = new LRUCache<>(size);
    }

    @Override
    public void putStatement(String sql, Statement value) {
        cache.put(sql, value);
    }

    @Override
    public void putStatements(String sql, Statements value) {
        cache.put(sql, value);
    }

    @Override
    public Statement getStatement(String sql) {
        return (Statement)cache.get(sql);
    }

    @Override
    public Statements getStatements(String sql) {
        return (Statements)cache.get(sql);
    }

    @Override
    public void put(String sql, Object value) {
        cache.put(sql, value);
    }

    @Override
    public <T> T get(String sql, Class<T> clazz) {
        return clazz.cast(cache.get(sql));
    }

    private static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private static final long serialVersionUID = 1L;
        private final int maxSize;

        public LRUCache(int maxSize) {
            this(maxSize, 16, 0.75F, false);
        }

        public LRUCache(int maxSize, int initialCapacity, float loadFactor, boolean accessOrder) {
            super(initialCapacity, loadFactor, accessOrder);
            this.maxSize = maxSize;
        }

        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return this.size() > this.maxSize;
        }
    }
}
