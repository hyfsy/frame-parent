
package io.github.hyfsy.frame.core.registry.nacos.multi;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.util.StringUtils;

import com.alibaba.nacos.api.naming.NamingMaintainService;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.client.naming.NacosNamingMaintainService;
import com.alibaba.nacos.client.naming.NacosNamingService;

public class NacosUtil {

    private static final Map<Object, String> cache = new ConcurrentHashMap<>();
    private static final String UNKNOWN = "UNKNOWN";

    private static Field NacosNamingServiceEndpointField;
    private static Field NacosNamingServiceServerListField;
    private static Field NacosNamingMaintainServiceEndpointField;
    private static Field NacosNamingMaintainServiceServerListField;

    private static Field NamingServiceProxyNamingServicesField;
    private static Field NamingMaintainServiceProxyNamingMaintainServicesField;

    private static boolean initFailed;

    static {
        try {
            NacosNamingServiceEndpointField = NacosNamingService.class.getDeclaredField("endpoint");
            NacosNamingServiceEndpointField.setAccessible(true);
            NacosNamingServiceServerListField = NacosNamingService.class.getDeclaredField("serverList");
            NacosNamingServiceServerListField.setAccessible(true);
            NacosNamingMaintainServiceEndpointField = NacosNamingMaintainService.class.getDeclaredField("endpoint");
            NacosNamingMaintainServiceEndpointField.setAccessible(true);
            NacosNamingMaintainServiceServerListField = NacosNamingMaintainService.class.getDeclaredField("serverList");
            NacosNamingMaintainServiceServerListField.setAccessible(true);
            NamingServiceProxyNamingServicesField = NamingServiceProxy.class.getDeclaredField("namingServices");
            NamingServiceProxyNamingServicesField.setAccessible(true);
            NamingMaintainServiceProxyNamingMaintainServicesField =
                NamingMaintainServiceProxy.class.getDeclaredField("namingMaintainServices");
            NamingMaintainServiceProxyNamingMaintainServicesField.setAccessible(true);
        } catch (NoSuchFieldException ignored) {
            initFailed = true;
        }
    }

    private static String getIdentifierByServer(Object nacosService) {
        if (nacosService instanceof NamingService) {
            return getIdentifierByServer((NamingService)nacosService);
        } else if (nacosService instanceof NamingMaintainService) {
            return getIdentifierByServer((NamingMaintainService)nacosService);
        } else {
            return null;
        }
    }

    public static String getIdentifierByServer(NamingService namingService) {
        if (initFailed) {
            return null;
        }
        String identifier = cache.get(namingService);
        if (UNKNOWN.equals(identifier)) {
            return null;
        }
        if (identifier == null) {
            if (namingService instanceof NacosNamingService) {
                try {
                    identifier = (String)NacosNamingServiceEndpointField.get(namingService);
                } catch (Throwable ignored) {
                }
                if (StringUtils.isEmpty(identifier)) {
                    try {
                        identifier = (String)NacosNamingServiceServerListField.get(namingService);
                    } catch (Throwable ignored) {
                    }
                }
            } else if (namingService instanceof NamingServiceProxy) {
                try {
                    List<NamingService> namingServices =
                        (List<NamingService>)NamingServiceProxyNamingServicesField.get(namingService);
                    return getIdentifierByServer(namingServices.get(0));
                } catch (Throwable ignored) {
                }
            }
            cache.put(namingService, identifier == null ? UNKNOWN : identifier);
        }
        // throw new UnsupportedOperationException("namingService not NacosNamingService");
        return identifier;
    }

    public static String getIdentifierByServer(NamingMaintainService namingMaintainService) {
        if (initFailed) {
            return null;
        }
        String identifier = cache.get(namingMaintainService);
        if (UNKNOWN.equals(identifier)) {
            return null;
        }
        if (identifier == null) {
            if (namingMaintainService instanceof NacosNamingMaintainService) {
                try {
                    identifier = (String)NacosNamingMaintainServiceEndpointField.get(namingMaintainService);
                } catch (Throwable ignored) {
                }
                if (StringUtils.isEmpty(identifier)) {
                    try {
                        identifier = (String)NacosNamingMaintainServiceServerListField.get(namingMaintainService);
                    } catch (Throwable ignored) {
                    }
                }
            } else if (namingMaintainService instanceof NamingMaintainServiceProxy) {
                try {
                    List<NamingMaintainService> namingMaintainServices =
                        (List<NamingMaintainService>)NamingMaintainServiceProxyNamingMaintainServicesField
                            .get(namingMaintainService);
                    return getIdentifierByServer(namingMaintainServices.get(0));
                } catch (Throwable ignored) {
                }
            }
            cache.put(namingMaintainService, identifier == null ? UNKNOWN : identifier);
        }
        // throw new UnsupportedOperationException("namingMaintainService not NacosNamingMaintainService");
        return identifier;
    }
}
