

package io.github.hyfsy.frame.core.route.discovery.git;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.DefaultPropertiesPersister;
import org.springframework.util.PropertiesPersister;

/**
 * @author hyf
 * @since 1.0.0
 */
public class GitPropertiesResource {

    public static final String DEFAULT_FILE_PATH = "git.properties";

    private static final Logger LOG = LoggerFactory.getLogger(GitPropertiesResource.class);

    private static final PropertiesPersister propertiesPersister = new DefaultPropertiesPersister();

    private final Map<String, String> properties = new HashMap<>();
    private final String filePath;
    private ResourceLoader resourceLoader;
    private ClassLoader classLoader;
    private boolean exists;

    public GitPropertiesResource(ResourceLoader resourceLoader) {
        this(resourceLoader, "classpath:" + DEFAULT_FILE_PATH);
    }

    public GitPropertiesResource(ClassLoader classLoader) {
        this(classLoader, DEFAULT_FILE_PATH);
    }

    public GitPropertiesResource(ResourceLoader resourceLoader, String filePath) {
        this.resourceLoader = resourceLoader;
        this.filePath = filePath;
        load();
    }

    public GitPropertiesResource(ClassLoader classLoader, String filePath) {
        this.classLoader = classLoader;
        this.filePath = filePath;
        load();
    }

    private void load() {
        // jar情况必定会先查找 BOOT-INF/classes 下的，保证肯定能获取项目下的配置，而不是jar包里的
        if (resourceLoader != null) {
            Resource resource = resourceLoader.getResource(filePath);
            try {
                InputStream is = resource.exists() ? resource.getInputStream() : null;
                properties.putAll(readPropertiesFile(is));
            } catch (IOException e) {
                LOG.warn("git properties resource open failed", e);
            }
        } else if (classLoader != null) {
            InputStream resource = classLoader.getResourceAsStream(filePath);
            properties.putAll(readPropertiesFile(resource));
        } else {
            InputStream resource = ClassLoader.getSystemResourceAsStream(filePath);
            properties.putAll(readPropertiesFile(resource));
        }
    }

    private Map<String, String> readPropertiesFile(InputStream is) {
        Map<String, String> propertyMap = new HashMap<>();

        if (is == null) {
            return propertyMap;
        }

        try {
            Properties properties = new Properties();
            propertiesPersister.load(properties, is);
            for (String key : properties.stringPropertyNames()) {
                propertyMap.put(key, properties.getProperty(key));
            }
            this.exists = true;
        } catch (IOException e) {
            LOG.error("git properties file read failed", e);
        }
        return propertyMap;
    }

    public boolean exists() {
        return this.exists;
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public String getProperty(String key) {
        return getProperties().get(key);
    }

    // ===================================== custom ======================================

    public String getLastCommitTime() {
        return getProperty("git.commit.time");
    }

    public String getLastCommitVersion() {
        return getProperty("git.commit.version");
    }

    public String getLastCommitIdAbbrev() {
        return getProperty("git.commit.id.abbrev");
    }

    public String getLastCommitId() {
        return getProperty("git.commit.id");
    }

    public String getTotalCommitCount() {
        return getProperty("git.total.commit.count");
    }

    public String getBuildVersion() {
        return getProperty("git.build.version");
    }

    public String getBuildTime() {
        return getProperty("git.build.time");
    }

    public String getBuildHost() {
        return getProperty("git.build.host");
    }

    public String getBranch() {
        return getProperty("git.branch");
    }

    // ===================================== rarely used ======================================

    public String getBuildUserEmail() {
        return getProperty("git.build.user.email");
    }

    public String getBuildUserName() {
        return getProperty("git.build.user.name");
    }

    public String getClosetTagCommitCount() {
        return getProperty("git.closet.tag.commit.count");
    }

    public String getClosetTagName() {
        return getProperty("git.closet.tag.name");
    }

    public String getLastCommitIdDescription() {
        return getProperty("git.commit.id.describe");
    }

    public String getLastCommitIdDescriptionShort() {
        return getProperty("git.commit.id.describe-short");
    }

    public String getLastCommitMessage() {
        return getProperty("git.commit.message.full");
    }

    public String getLastCommitMessageShort() {
        return getProperty("git.commit.message.short");
    }

    public String getLastCommitUserEmail() {
        return getProperty("git.commit.user.email");
    }

    public String getLastCommitUserName() {
        return getProperty("git.commit.user.name");
    }

    public String getDirty() {
        return getProperty("git.dirty");
    }

    public String getRemoteOriginUrl() {
        return getProperty("git.remote.origin.url");
    }

    public String getTags() {
        return getProperty("git.labels");
    }
}
