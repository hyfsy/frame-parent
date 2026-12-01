
package io.github.hyfsy.common.route;

import io.github.hyfsy.common.utils.CommonStringUtil;
import io.github.hyfsy.frame.core.route.TransmissionHeadersProvider;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @author hyf
 * @since 1.0.0
 */
public class BaggageTransmissionHeadersProvider implements TransmissionHeadersProvider, EnvironmentAware {

    public static final String KEY = "frame.baggage";

    private Environment environment;

    @Override
    public List<String> getTransmissionHeaders() {
        String baggage = environment.getProperty(KEY);
        if (CommonStringUtil.isBlank(baggage)) {
            return Collections.emptyList();
        }
        Set<String> headers = StringUtils.commaDelimitedListToSet(baggage);
        return new ArrayList<>(headers);
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
