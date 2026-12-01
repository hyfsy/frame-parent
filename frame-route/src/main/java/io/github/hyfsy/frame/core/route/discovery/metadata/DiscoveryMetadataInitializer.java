

package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.Map;

/**
 * 运行时收集元数据信息
 *
 * @since 1.0.0
 * @author hyf
 */
public interface DiscoveryMetadataInitializer {

    Map<String, String> initiateMetadataMap();

}
