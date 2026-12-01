package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import java.io.IOException;
import java.util.Collection;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import org.springframework.data.redis.connection.NamedNode;
import org.springframework.data.redis.connection.RedisSentinelConnection;
import org.springframework.data.redis.connection.RedisServer;

public class ShadowConnectionRedisSentinelConnection implements RedisSentinelConnection, ShadowRedisConnectionProxy {

    private final RedisSentinelConnection delegate;

    public ShadowConnectionRedisSentinelConnection(RedisSentinelConnection delegate) {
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
        master = (NamedNode) RedisShadowTable.shadow(master);
        delegate.failover(master);
    }

    @Override
    public Collection<RedisServer> masters() {
        Collection<RedisServer> masters = delegate.masters();
        masters = (Collection<RedisServer>) RedisShadowTable.shadow(masters);
        return masters;
    }

    @Override
    public Collection<RedisServer> slaves(NamedNode master) {
        master = (NamedNode) RedisShadowTable.shadow(master);
        Collection<RedisServer> slaves = delegate.slaves(master);
        slaves = (Collection<RedisServer>) RedisShadowTable.shadow(slaves);
        return slaves;
    }

    @Override
    public void remove(NamedNode master) {
        master = (NamedNode) RedisShadowTable.shadow(master);
        delegate.remove(master);
    }

    @Override
    public void monitor(RedisServer master) {
        master = (RedisServer) RedisShadowTable.shadow(master);
        delegate.monitor(master);
    }

    public RedisSentinelConnection getDelegate() {
        return delegate;
    }

}
