

package io.github.hyfsy.frame.core.route;

import java.util.List;

/**
 * @author hyf
 * @since 1.0.0
 */
public interface TransmissionHeadersProvider extends TransmissionProvider {

    List<String> getTransmissionHeaders();

}
