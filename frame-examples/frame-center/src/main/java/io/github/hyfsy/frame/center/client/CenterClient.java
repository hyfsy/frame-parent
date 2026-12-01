
package io.github.hyfsy.frame.center.client;

import java.util.*;

import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.center.common.BroadcastCmd;
import io.github.hyfsy.frame.center.common.CallTopology;
import io.github.hyfsy.frame.center.common.CenterUtil;
import io.github.hyfsy.frame.center.common.MixUtil;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.alibaba.fastjson.JSON;

import lombok.Data;

/**
 * @author hyf
 * @since 1.0.0
 */
public class CenterClient {

    private static final CallOption DEFAULT_CALL_OPTION = new CallOption();

    private final String serviceId;
    private RestTemplate restTemplate;

    public CenterClient(String serviceId, RestTemplate restTemplate) {
        this.serviceId = serviceId;
        this.restTemplate = restTemplate;
    }

    public String get(String uri) {
        return get(uri, Collections.emptyMap());
    }

    public String get(String uri, Map<String, String> headers) {
        return request("GET", uri, headers, null);
    }

    public String post(String uri, String body) {
        return post(uri, Collections.emptyMap(), body);
    }

    public String post(String uri, Map<String, String> headers, String body) {
        return request("POST", uri, headers, body);
    }

    public String put(String uri, String body) {
        return post(uri, Collections.emptyMap(), body);
    }

    public String put(String uri, Map<String, String> headers, String body) {
        return request("PUT", uri, headers, body);
    }

    public String delete(String uri) {
        return delete(uri, null);
    }

    public String delete(String uri, String body) {
        return post(uri, Collections.emptyMap(), body);
    }

    public String delete(String uri, Map<String, String> headers, String body) {
        return request("DELETE", uri, headers, body);
    }

    public String request(String method, String uri, Map<String, String> headers, String body) {
        return request(method, uri, headers, body, DEFAULT_CALL_OPTION);
    }

    public String request(String method, String uri, Map<String, String> headers, String body, CallOption option) {
        BroadcastCmd request = new BroadcastCmd();
        request.setClusterIdentifier(CenterUtil.getClusterIdentifier());
        request.setServiceIdentifier(CenterUtil.getServiceIdentifier());
        request.setInstanceIdentifier(CenterUtil.getInstanceIdentifier());
        request.setCallTopology(option.getCallTopology());
        request.setServiceId(serviceId);
        request.setUri(uri);
        request.setMethod(method);
        Map<String, List<String>> headers0 = new HashMap<>();
        // 放在前面优先
        headers.forEach((name, value) -> {
            name = name.toLowerCase();
            headers0.putIfAbsent(name, new ArrayList<>());
            headers0.get(name).add(value);
        });
        if (option.isWithCurrentRequestHeaders()) {
            HttpServletRequest httpServletRequest = MixUtil.getRequest();
            for (String name : Collections.list(httpServletRequest.getHeaderNames())) {
                name = name.toLowerCase();
                headers0.putIfAbsent(name, new ArrayList<>());
                headers0.get(name).addAll(Collections.list(httpServletRequest.getHeaders(name)));
            }
        }
        request.setHeaders(headers0);
        request.setBody(body);

        String centerRequestBody = JSON.toJSONString(request);
        ServiceInstance instance = CenterUtil.getCenterServiceInstance();

        String url = instance.getUri() + CenterUtil.CENTER_BROADCAST_URI;
        MultiValueMap<String, String> header = new LinkedMultiValueMap<>();
        header.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_UTF8_VALUE);
        option.getCenterRequestHeaders().forEach(header::add);
        ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(centerRequestBody, header), String.class);
        return response.getBody();
    }

    @Data
    public static class CallOption {
        // call request
        private int callTopology = CallTopology.builder().clusterAll().excludeSelfCluster().instanceOne().build();
        private boolean withCurrentRequestHeaders = true;
        // center request
        private Map<String, String> centerRequestHeaders = new HashMap<>();
    }
}
