package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionProxy;
import org.springframework.data.redis.connection.NamedNode;
import org.springframework.data.redis.connection.RedisSentinelConnection;
import org.springframework.data.redis.connection.RedisServer;

import java.io.IOException;
import java.util.Collection;

public class ShadowKeyRedisSentinelConnection implements RedisSentinelConnection, ShadowRedisConnectionProxy {

    private final RedisSentinelConnection delegate;

    public ShadowKeyRedisSentinelConnection(RedisSentinelConnection delegate) {
        this.delegate = delegate;
    }

    @Override
    public boolean isOpen() {
        return delegate.isOpen();
    }

    @Override
    public void close() throws IOException {
        delegate.close();
    }

    @Override
    public void failover(NamedNode master) {
        delegate.failover(master);
    }

    @Override
    public Collection<RedisServer> masters() {
        return delegate.masters();
    }

    @Override
    public Collection<RedisServer> slaves(NamedNode master) {
        return delegate.slaves(master);
    }

    @Override
    public void remove(NamedNode master) {
        delegate.remove(master);
    }

    @Override
    public void monitor(RedisServer master) {
        delegate.monitor(master);
    }

    public RedisSentinelConnection getDelegate() {
        return delegate;
    }

}
