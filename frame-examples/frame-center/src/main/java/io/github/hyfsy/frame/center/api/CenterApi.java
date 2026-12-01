
package io.github.hyfsy.frame.center.api;

import io.github.hyfsy.frame.center.client.CenterClient;
import io.github.hyfsy.frame.api.model.Response;
import io.github.hyfsy.frame.center.common.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author hyf
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v4/center")
public class CenterApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(CenterApi.class);

    @Resource
    private ServiceBroadcaster serviceBroadcaster;
    @Resource
    private RestTemplate restTemplate;

    private final ExecutorService executorService = new ThreadPoolExecutor(8, 8, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(), new ThreadFactory() {
        private final AtomicInteger counter = new AtomicInteger();

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setDaemon(true);
            thread.setName("BROADCAST-DISPATCHER-" + counter.incrementAndGet());
            return thread;
        }
    });

    @RequestMapping("/test/aop")
    public String aop() {

        return "Hello, AOP!";
    }

    @RequestMapping("/test")
    public String test() {
        System.out.println("needProcess: " + CenterUtil.needProcess());
        int callTopology = CallTopology.builder().clusterAll().excludeSelfCluster().excludeSelfInstance().instanceOne().build();
        TopologyData topologyData = new TopologyData(callTopology, CenterUtil.getClusterIdentifier(), CenterUtil.getServiceIdentifier(), CenterUtil.getInstanceIdentifier());
        serviceBroadcaster.broadcast("frame-security", topologyData, instance -> {
            System.out.println(instance.getUri());
        });
        return "Hello!";
    }

    @Resource
    private CenterClient client;
    @Resource
    private CenterSwitcher switcher;

    @RequestMapping("/test/broadcast")
    public String broadcastToCenter() {
        String serviceId = "frame-center";
        String uri = "/api/v4/center/test";
        Map<String, String> headers = new HashMap<>();
        // headers.put("Content-Type", "application/json");
        String method = HttpMethod.GET.name();
        String body = "hello";
        CenterClient.CallOption callOption = new CenterClient.CallOption();
        // callOption.setCallTopology(CallTopology.builder()
        //                 .clusterAll() // 转发到所有nacos
        //                 .excludeSelfCluster() // 排除当前nacos
        //                 .instanceOne() // 每个集群下选择一个服务实例
        //                 .excludeSelfInstance() // 排除当前服务实例
        //                 .build());
        String response = client.request(method, uri, headers, body, callOption);
        System.out.println(response);
        return response;
    }

    @PostMapping("/broadcast")
    public Response<BroadcastResponse> broadcast(@RequestBody @Validated BroadcastCmd cmd) {
        String uniqueId = UUID.randomUUID().toString();

        String uri = (cmd.getUri().startsWith("/") ? "" : "/") + cmd.getUri();
        HttpMethod method = HttpMethod.resolve(cmd.getMethod().toUpperCase());
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(cmd.getHeaders());
        headers.add(CenterUtil.REQUEST_UNIQUE_ID_HEADER, uniqueId);
        headers.add(CenterUtil.CLUSTER_IDENTIFIER_HEADER, cmd.getClusterIdentifier());
        headers.add(CenterUtil.SERVICE_IDENTIFIER_HEADER, cmd.getServiceIdentifier());
        headers.add(CenterUtil.INSTANCE_IDENTIFIER_HEADER, cmd.getInstanceIdentifier());
        headers.add(CenterUtil.CALL_TOPOLOGY_HEADER, String.valueOf(cmd.getCallTopology()));
        BroadcastRequest request = new BroadcastRequest(uniqueId, uri, method, headers, cmd.getBody());

        List<String> instances = new ArrayList<>();

        try {
            TopologyData topologyData = new TopologyData(cmd.getCallTopology(), cmd.getClusterIdentifier(), cmd.getServiceIdentifier(), cmd.getInstanceIdentifier());
            serviceBroadcaster.broadcast(cmd.getServiceId(), topologyData, instance -> {
                instances.add(instance.getUri().toString());
                call(request, instance);
            });
        } finally {
            logRequest(request, instances);
        }

        BroadcastResponse response = new BroadcastResponse();
        response.setUniqueId(uniqueId);
        return Response.success(response);
    }

    private void call(BroadcastRequest request, ServiceInstance instance) {
        String url = instance.getUri() + request.getUri();
        executorService.execute(() -> {
            try {
                restTemplate.execute(url, request.getMethod(), new RequestCallback() {
                    @Override
                    public void doWithRequest(ClientHttpRequest clientHttpRequest) throws IOException {
                        clientHttpRequest.getHeaders().putAll(request.getHeaders());
                        if (request.getBody() != null) {
                            restTemplate.httpEntityCallback(request.getBody()).doWithRequest(clientHttpRequest);
                        }
                    }
                }, new ResponseExtractor<Void>() {
                    @Override
                    public Void extractData(ClientHttpResponse response) throws IOException {
                        HttpStatus statusCode = response.getStatusCode();
                        if (statusCode.is4xxClientError() || statusCode.is5xxServerError()) {
                            LOGGER.error("Broadcast response error, instance: {}, requestId: {}, response: {}", instance.getUri(), request.getRequestId(), response);
                        } else {
                            if (LOGGER.isDebugEnabled()) {
                                String result = MixUtil.readAsString(response.getBody());
                                LOGGER.debug("Broadcast response success, instance: {}, requestId: {}, response: {}", instance.getUri(), request.getRequestId(), result);
                            }
                        }
                        // TODO 返回结果处理，聚合
                        return null;
                    }
                });
            } catch (RestClientException e) {
                LOGGER.error("Broadcast request failed, instance: {}, requestId: {}", instance.getUri(), request.getRequestId(), e);
            }
        });
    }

    private void logRequest(BroadcastRequest request, List<String> instances) {
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("Receive broadcast request\ninstances: {}\nrequest: {}", instances, request);
        }
    }

    @Data
    @AllArgsConstructor
    private static class BroadcastRequest {

        private String requestId;
        private String uri;
        private HttpMethod method;
        private HttpHeaders headers;
        private String body;

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("\n").append("BroadcastRequest: ").append(requestId).append("\n").append(getMethod()).append(" ").append(getUri()).append("\n");
            if (getHeaders() != null) {
                for (Map.Entry<String, List<String>> entry : getHeaders().entrySet()) {
                    for (String value : entry.getValue()) {
                        sb.append(entry.getKey()).append(": ").append(value).append("\n");
                    }
                }
            }
            sb.append("\n").append(getBody()).append("\n");
            return sb.toString();
        }
    }
}
