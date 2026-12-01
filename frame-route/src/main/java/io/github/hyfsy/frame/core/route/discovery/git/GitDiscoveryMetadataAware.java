
package io.github.hyfsy.frame.core.route.discovery.git;

import java.util.Map;

import io.github.hyfsy.frame.core.route.discovery.metadata.DiscoveryMetadataAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.io.ResourceLoader;

public class GitDiscoveryMetadataAware implements ResourceLoaderAware, DiscoveryMetadataAware {

    private ResourceLoader resourceLoader;

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void setMetadataMap(Map<String, String> metadata) {
        GitPropertiesResource resource = new GitPropertiesResource(resourceLoader);
        if (resource.exists()) {
            fillMetadata(metadata, resource);
        }
    }

    protected void fillMetadata(Map<String, String> metadata, GitPropertiesResource resource) {
        metadata.put("git.commit.id", resource.getLastCommitIdAbbrev());
        metadata.put("git.commit.version", resource.getLastCommitTime() + "-" + resource.getTotalCommitCount());
        metadata.put("git.branch", resource.getBranch());
        metadata.put("maven.build.time", resource.getBuildTime());
        metadata.put("maven.version", resource.getBuildVersion());
    }
}
