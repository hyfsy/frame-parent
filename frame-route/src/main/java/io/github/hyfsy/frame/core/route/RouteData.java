
package io.github.hyfsy.frame.core.route;

import java.io.IOException;

import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

public class RouteData {

    @Deprecated
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String traceId;
    private String appId;
    private String tag;

    @Deprecated
    public static RouteData create(String tag) {
        RouteData routeData = new RouteData();
        routeData.setTag(tag);
        return routeData;
    }

    @Deprecated
    public static RouteData parse(String s) {
        if (!StringUtils.hasText(s)) {
            return null;
        }
        try {
            RouteData routeData = MAPPER.readValue(s, RouteData.class);
            return routeData;
        } catch (IOException e) {
            throw new RuntimeException("json parse failed", e);
        }
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    // @Deprecated
    // @Override
    // public String toString() {
    //     StringBuilder sb = new StringBuilder();
    //     sb.append("{");
    //     if (traceId != null) {
    //         sb.append("\"traceId\": \"").append(traceId).append("\", ");
    //     }
    //     if (appId != null) {
    //         sb.append("\"appId\": \"").append(appId).append("\", ");
    //     }
    //     if (tag != null) {
    //         sb.append("\"tag\": \"").append(tag).append("\", ");
    //     }
    //     if (sb.length() > 1) {
    //         sb.delete(sb.length() - 2, sb.length());
    //     }
    //     sb.append("}");
    //     return sb.toString();
    // }
}
