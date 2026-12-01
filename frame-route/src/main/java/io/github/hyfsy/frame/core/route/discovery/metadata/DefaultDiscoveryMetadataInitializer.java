

package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

/**
 * 运行时收集元数据信息
 *
 * @since 1.0.0
 * @author hyf
 */
public class DefaultDiscoveryMetadataInitializer implements DiscoveryMetadataInitializer {

    @Autowired(required = false)
    private List<DiscoveryMetadataAware> discoveryMetadataAwareList = new ArrayList<>();

    private Map<String, String> metadata = new HashMap<>();

    @Override
    public Map<String, String> initiateMetadataMap() {
        if (!CollectionUtils.isEmpty(discoveryMetadataAwareList)) {
            discoveryMetadataAwareList.forEach(a -> a.setMetadataMap(metadata));
        }
        return metadata;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }
}
