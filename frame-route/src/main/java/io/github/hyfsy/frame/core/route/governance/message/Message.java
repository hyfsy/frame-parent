
package io.github.hyfsy.frame.core.route.governance.message;

import java.util.Map;

public interface Message {

    Map<String, String> getHeaders();

    String getHeader(String key);

    Object payload();

}
