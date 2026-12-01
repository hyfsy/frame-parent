
package io.github.hyfsy.frame.swh;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;

public class ServiceMetadataTagProvider implements TagProvider {

    private final ServiceMetadata serviceMetadata;

    public ServiceMetadataTagProvider(ServiceMetadata serviceMetadata) {
        this.serviceMetadata = serviceMetadata;
    }

    @Override
    public String getTag() {
        return serviceMetadata.getMetadata(MetadataKey.TAG);
    }
}
