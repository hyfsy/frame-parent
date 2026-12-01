
package io.github.hyfsy.frame.core.route.governance.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class JacksonConfigParser implements ConfigParser {

    private static final Logger LOG = LoggerFactory.getLogger(JacksonConfigParser.class);

    private final ObjectMapper objectMapper;

    public JacksonConfigParser() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.objectMapper = objectMapper;
    }

    @Override
    public GovernanceConfig parse(String config) {
        if (!StringUtils.hasText(config)) {
            return null;
        }
        try {
            return objectMapper.readValue(config, GovernanceConfig.class);
        } catch (IOException e) {
            // throw new IllegalArgumentException("Failed to parse json config", e);
            LOG.error("Failed to parse json config", e);
            return null;
        }
    }

    @Override
    public String parse(GovernanceConfig governanceConfig) {
        if (governanceConfig == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(governanceConfig);
        } catch (JsonProcessingException e) {
            // throw new IllegalArgumentException("Failed to parse config to json", e);
            LOG.error("Failed to parse config to json", e);
            return null;
        }
    }
}
