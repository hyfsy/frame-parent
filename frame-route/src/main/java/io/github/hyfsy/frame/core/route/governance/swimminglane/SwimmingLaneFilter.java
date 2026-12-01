
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.List;

import io.github.hyfsy.frame.core.route.Server;

public interface SwimmingLaneFilter {

    /**
     * 过滤服务
     * 
     * @param serviceId 服务名
     * @param swimmingLaneConfig 泳道配置
     * @param servers 服务列表
     * @param chain 泳道过滤链
     * @return 过滤过服务返回true，否则返回false
     */
    boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers, FilterChain chain);

    interface FilterChain {
        boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers);
    }

    class VirtualFilterChain implements FilterChain {

        private final List<SwimmingLaneFilter> filters;
        private int pos;

        public VirtualFilterChain(List<SwimmingLaneFilter> filters) {
            this.filters = filters;
        }

        @Override
        public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {
            if (this.pos != this.filters.size()) {
                this.pos++;
                SwimmingLaneFilter nextFilter = this.filters.get(this.pos - 1);
                return nextFilter.doFilter(serviceId, swimmingLaneConfig, servers, this);
            }
            return false;
        }
    }

    class FilterChainManager implements FilterChain {

        private final List<SwimmingLaneFilter> filters;

        public FilterChainManager(List<SwimmingLaneFilter> filters) {
            this.filters = filters;
        }

        @Override
        public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {
            return new VirtualFilterChain(filters).doFilter(serviceId, swimmingLaneConfig, servers);
        }
    }

}
