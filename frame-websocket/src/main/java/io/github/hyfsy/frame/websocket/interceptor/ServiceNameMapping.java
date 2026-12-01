package io.github.hyfsy.frame.websocket.interceptor;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;

import java.util.LinkedHashMap;
import java.util.Map;

public class ServiceNameMapping implements EnvironmentAware {

    private static final Logger LOG =
            LoggerFactory.getLogger(ServiceNameMapping.class);

    // map结构的配置 real_service_name -> alias_service_name
    public static final String SERVICE_NAME_MAPPINGS_KEY =
            FrameConstants.PROPERTY_PREFIX + ".websocket.gateway.service-name-mappings";

    private final String serviceNameMappingKey;

    private Environment environment;
    private ServiceNameMappings serviceNameMappings;

    public ServiceNameMapping() {
        this(SERVICE_NAME_MAPPINGS_KEY);
    }

    public ServiceNameMapping(String serviceNameMappingKey) {
        this.serviceNameMappingKey = serviceNameMappingKey;
    }

    public String getReal(String serviceNameAlias) {
        if (serviceNameMappings == null) {
            return serviceNameAlias;
        }
        return serviceNameMappings.getReal(serviceNameAlias);
    }

    public String getAlias(String serviceName) {
        if (serviceNameMappings == null) {
            return serviceName;
        }
        return serviceNameMappings.getAlias(serviceName);
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
        refreshServiceNameMappings();
    }

    public void refreshServiceNameMappings() {
        Map<String, String> serviceNameMappings = new LinkedHashMap<>();
        Binder.get(environment).bind(serviceNameMappingKey, Bindable.ofInstance(serviceNameMappings));
        this.serviceNameMappings = loadServiceNameMappings(serviceNameMappings);
    }

    private ServiceNameMappings loadServiceNameMappings(Map<String, String> serviceNameMappings) {
        Map<String, String> reversedServiceNameMappings = loadReversedServiceNameMappings(serviceNameMappings);
        return new ServiceNameMappings(serviceNameMappings, reversedServiceNameMappings);
    }

    private Map<String, String> loadReversedServiceNameMappings(Map<String, String> serviceNameMappings) {
        Map<String, String> reversedMapper = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : serviceNameMappings.entrySet()) {
            String oldMapping = reversedMapper.get(entry.getValue());
            if (oldMapping != null) {
                LOG.warn("Detected duplicate service name alias mapping, ignore reverse mapper: {} -> {}",
                        entry.getKey(), entry.getValue());
                continue; // ignored
            }
            reversedMapper.put(entry.getValue(), entry.getKey());
        }
        return reversedMapper;
    }

    private static class ServiceNameMappings {

        private final Map<String, String> mapper;
        private final Map<String, String> reversedMapper;

        public ServiceNameMappings(Map<String, String> mapper, Map<String, String> reversedMapper) {
            this.mapper = mapper;
            this.reversedMapper = reversedMapper;
        }

        public String getReal(String serviceNameAlias) {
            String serviceName = reversedMapper.get(serviceNameAlias);
            if (serviceName == null) {
                return serviceNameAlias;
            }
            return serviceName;
        }

        public String getAlias(String serviceName) {
            String serviceNameAlias = mapper.get(serviceName);
            if (serviceNameAlias == null) {
                return serviceName;
            }
            return serviceNameAlias;
        }
    }
}
