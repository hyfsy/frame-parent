
package io.github.hyfsy.frame.core.route;

import java.util.Map;

public interface Server {

    Map<String, String> getMetadata();

    String getHost();

    int getPort();

}
