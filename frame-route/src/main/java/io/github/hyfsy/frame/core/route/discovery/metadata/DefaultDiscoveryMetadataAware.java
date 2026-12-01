
package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Random;

import io.github.hyfsy.frame.core.route.discovery.MetadataKey;

public class DefaultDiscoveryMetadataAware implements DiscoveryMetadataAware {

    @Override
    public void setMetadataMap(Map<String, String> metadata) {
        String id = new SimpleDateFormat("yyyyMMdd_HHmmssSSS_").format(new Date()) + new Random().nextInt(9999);
        metadata.put(MetadataKey.APP_ID, id);
    }
}
