
package io.github.hyfsy.frame.swh;

import org.springframework.beans.factory.annotation.Value;

public class NacosPropertiesTagProvider implements TagProvider {

    @Value("${spring.cloud.nacos.discovery.metadata.tag:}")
    private String tag;

    @Override
    public String getTag() {
        return tag;
    }
}
