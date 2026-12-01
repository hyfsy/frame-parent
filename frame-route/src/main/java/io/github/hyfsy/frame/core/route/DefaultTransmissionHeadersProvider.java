
package io.github.hyfsy.frame.core.route;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class DefaultTransmissionHeadersProvider implements TransmissionHeadersProvider, EnvironmentAware {

    private static final String DEFAULT_KEY = FrameConstants.PROPERTY_PREFIX + ".transmission-headers";

    private final String propertyName;
    private Environment environment;

    public DefaultTransmissionHeadersProvider() {
        this(DEFAULT_KEY);
    }

    public DefaultTransmissionHeadersProvider(String propertyName) {
        this.propertyName = propertyName;
    }

    @Override
    public List<String> getTransmissionHeaders() {
        if (environment == null) {
            return Collections.emptyList();
        }
        String headerNames = environment.getProperty(propertyName);
        if (!StringUtils.hasText(headerNames)) {
            return Collections.emptyList();
        }
        Set<String> headers = StringUtils.commaDelimitedListToSet(headerNames);
        return new ArrayList<>(headers);
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
