

package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.Map;

import org.springframework.beans.factory.Aware;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public interface DiscoveryMetadataAware extends Aware {

    void setMetadataMap(Map<String, String> metadata);

}
