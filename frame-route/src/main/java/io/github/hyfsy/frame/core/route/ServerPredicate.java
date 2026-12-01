

package io.github.hyfsy.frame.core.route;

import java.util.List;

/**
 * @author hyf
 * @since 1.0.0
 */
public interface ServerPredicate {

    /**
     * v1
     * 
     * @deprecated {@link #filter}
     */
    @Deprecated
    default boolean apply(Server server) {
        return true; // 默认允许
    }

    /**
     * v1
     * 
     * @deprecated {@link #filter}
     */
    @Deprecated
    default void fallback(List<Server> servers) {
        servers.clear();
    }

    /**
     * v2
     */
    default List<Server> filter(String serviceId, List<Server> servers) {
        return servers;
    }
}
