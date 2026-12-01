
package io.github.hyfsy.frame.core.route.governance.config;

import javax.annotation.Nullable;

public interface ConfigListener {

    void subscribe(String configId, ConfigCallback callback);

    void unsubscribe(String configId, ConfigCallback callback);

    boolean publish(String configId, String config);

    String getConfig(String configId);

    interface ConfigCallback {
        void onConfigChanged(@Nullable String config);
    }
}
