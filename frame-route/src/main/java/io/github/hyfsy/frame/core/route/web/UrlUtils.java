
package io.github.hyfsy.frame.core.route.web;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.*;

public class UrlUtils {

    public static String decode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Exception ignored) {
            return s;
        }
    }

    public static URI getURI(String url) {
        if (url == null || url.isEmpty() || url.trim().isEmpty()) {
            return null;
        }
        try {
            return new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException("Parse uri failed: " + url, e);
        }
    }

    public static Map<String, List<String>> getQueries(URI uri) {
        if (uri == null) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> map = new LinkedHashMap<>();
        String query = uri.getQuery();
        if (query == null || query.isEmpty() || query.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        String[] parameterPairs = uri.getQuery().split("&");
        for (String parameterPair : parameterPairs) {
            int i = parameterPair.indexOf("=");
            if (i == -1) {
                continue;
            }
            String k = parameterPair.substring(0, i).trim();
            String v = parameterPair.substring(i + 1).trim();
            List<String> mapValues = map.computeIfAbsent(k, kk -> new LinkedList<>());
            mapValues.add(decode(v));
        }
        return map;
    }

    public static Map<String, List<String>> getCookies(Map<String, List<String>> headers) {
        Collection<String> values = headers.get("Cookie");
        if (values == null || values.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> map = new LinkedHashMap<>();
        for (String value : values) {
            String[] kvPairs = value.split(";");
            for (String kvPair : kvPairs) {
                int i = kvPair.indexOf("=");
                if (i == -1) {
                    continue;
                }
                String k = kvPair.substring(0, i).trim();
                String v = kvPair.substring(i + 1).trim();
                List<String> mapValues = map.computeIfAbsent(k, kk -> new LinkedList<>());
                mapValues.add(decode(v));
            }
        }

        return map;
    }
}
