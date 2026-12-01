

package io.github.hyfsy.frame.core.route;

import java.util.Collections;
import java.util.List;

/**
 * Experiment
 * <p>
 * TODO 支持配置中心动态添加、更改
 * 
 * @author hyf
 * @since 1.0.0
 */
public interface TransmissionProvider {

    default List<String> getTransmissionHeaders() {
        return Collections.emptyList();
    }

    default List<String> getTransmissionParameters() {
        return Collections.emptyList();
    }

    default List<String> getTransmissionCookies() {
        return Collections.emptyList();
    }
}
