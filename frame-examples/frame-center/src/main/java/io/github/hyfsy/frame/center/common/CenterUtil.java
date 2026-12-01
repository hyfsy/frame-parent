
package io.github.hyfsy.frame.center.common;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import io.github.hyfsy.frame.core.util.ApplicationContextUtil;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.env.Environment;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Random;

/**
 * @author hyf
 * @since 1.0.0
 */
public class CenterUtil {

    // request
    public static final String REQUEST_UNIQUE_ID_HEADER = "X-Center-Broadcast-Request-Id";
    public static final String CLUSTER_IDENTIFIER_HEADER = "X-Center-Broadcast-Cluster-Identifier";
    public static final String DEFAULT_CLUSTER_IDENTIFIER_VALUE = "DEFAULT";
    public static final String SERVICE_IDENTIFIER_HEADER = "X-Center-Broadcast-Service-Identifier";
    public static final String DEFAULT_SERVICE_IDENTIFIER_VALUE = "DEFAULT";
    public static final String INSTANCE_IDENTIFIER_HEADER = "X-Center-Broadcast-Instance-Identifier";
    public static final String DEFAULT_INSTANCE_IDENTIFIER_VALUE = "127.0.0.1:8848";
    public static final String CALL_TOPOLOGY_HEADER = "X-Center-Broadcast-Call-Topology";
    // response
    public static final String REQUEST_IGNORED_HEADER = "X-Center-Broadcast-Request-Ignored";

    public static final String CENTER_SERVICE_NAME = "frame-center";
    public static final String CENTER_BROADCAST_URI = "/api/v4/center/broadcast";

    private static String clusterIdentifier;
    private static String serviceIdentifier;
    private static String instanceIdentifier;

    public static boolean needProcess() {
        HttpServletRequest request = MixUtil.getRequest();
        if (!needProcessCenterRequest(request)) {
            HttpServletResponse response = MixUtil.getResponse();
            markNoNeedProcessCenterRequest(response);
            return false;
        }
        return true;
    }

    private static boolean needProcessCenterRequest(HttpServletRequest request) {
        CallTopology callTopology = getCallTopologyFromRequest(request);
        if (callTopology == null) {
            // 一律拒绝
            return false;
        }
        if (callTopology.isExcludeSelfCluster()) {
            if (getClusterIdentifier().equals(getClusterIdentifierFromRequest(request))) {
                return false;
            }
        }
        if (callTopology.isExcludeSelfInstance()) {
            if (getInstanceIdentifier().equals(getInstanceIdentifierFromRequest(request))) {
                return false;
            }
        }
        return true;
    }

    public static String getClusterIdentifier() {
        if (clusterIdentifier == null) {
            Environment environment = ApplicationContextUtil.getBean(Environment.class);
            String identifier = environment.getProperty("spring.cloud.nacos.discovery.endpoint");
            if (!StringUtils.hasText(identifier)) {
                identifier = environment.getProperty("spring.cloud.nacos.discovery.server-addr");
                if (!StringUtils.hasText(identifier)) {
                    identifier = DEFAULT_CLUSTER_IDENTIFIER_VALUE;
                }
            }
            clusterIdentifier = identifier;
        }
        return clusterIdentifier;
    }

    public static String getServiceIdentifier() {
        if (serviceIdentifier == null) {
            String identifier = ApplicationContextUtil.getBean(Environment.class).getProperty("spring.application.name");
            if (!StringUtils.hasText(identifier)) {
                identifier = DEFAULT_SERVICE_IDENTIFIER_VALUE;
            }
            serviceIdentifier = identifier;
        }
        return serviceIdentifier;
    }

    public static String getInstanceIdentifier() {
        if (instanceIdentifier == null) {
            String identifier = DEFAULT_INSTANCE_IDENTIFIER_VALUE;
            try {
                NacosDiscoveryProperties properties = ApplicationContextUtil.getBean(NacosDiscoveryProperties.class);
                if (properties != null) {
                    identifier = generateInstanceIdentifier(properties.getIp(), properties.getPort());
                }
            } catch (Exception ignored) {
            }
            instanceIdentifier = identifier;
        }
        return instanceIdentifier;
    }

    public static String generateInstanceIdentifier(String ip, int port) {
        return ip + ":" + port;
    }

    public static ServiceInstance getCenterServiceInstance() {
        List<ServiceInstance> instances = ApplicationContextUtil.getBean(DiscoveryClient.class).getInstances(CENTER_SERVICE_NAME);
        if (CollectionUtils.isEmpty(instances)) {
            throw new RuntimeException("No " + CENTER_SERVICE_NAME + " instance found.");
        }
        ServiceInstance instance = instances.get(new Random().nextInt(instances.size()));
        return instance;
    }

    private static CallTopology getCallTopologyFromRequest(HttpServletRequest request) {
        String callTopology = request.getHeader(CALL_TOPOLOGY_HEADER);
        if (!StringUtils.hasText(callTopology)) {
            return null;
        }
        return CallTopology.builder(Integer.parseInt(callTopology));
    }

    private static String getInstanceIdentifierFromRequest(HttpServletRequest request) {
        if (request == null) {
            return DEFAULT_INSTANCE_IDENTIFIER_VALUE;
        }
        String identifier = request.getHeader(INSTANCE_IDENTIFIER_HEADER);
        if (!StringUtils.hasText(identifier)) {
            identifier = DEFAULT_INSTANCE_IDENTIFIER_VALUE;
        }
        return identifier;
    }

    private static String getServiceIdentifierFromRequest(HttpServletRequest request) {
        if (request == null) {
            return DEFAULT_SERVICE_IDENTIFIER_VALUE;
        }
        String identifier = request.getHeader(SERVICE_IDENTIFIER_HEADER);
        if (!StringUtils.hasText(identifier)) {
            identifier = DEFAULT_SERVICE_IDENTIFIER_VALUE;
        }
        return identifier;
    }

    private static String getClusterIdentifierFromRequest(HttpServletRequest request) {
        if (request == null) {
            return DEFAULT_CLUSTER_IDENTIFIER_VALUE;
        }
        String identifier = request.getHeader(CLUSTER_IDENTIFIER_HEADER);
        if (!StringUtils.hasText(identifier)) {
            identifier = DEFAULT_CLUSTER_IDENTIFIER_VALUE;
        }
        return identifier;
    }

    private static void markNoNeedProcessCenterRequest(HttpServletResponse response) {
        if (response != null) {
            response.setHeader(REQUEST_IGNORED_HEADER, "1");
        }
    }
}
