package io.github.hyfsy.frame.core.route.loadbalancer;

import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;

import java.util.function.Function;

public interface ServiceInstanceListSupplierWrapper
        extends Function<ServiceInstanceListSupplier, ServiceInstanceListSupplier> {
}
