
package io.github.hyfsy.frame.core.route.spring;

import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class SpringConstants {
    public static final MultiValueMap<String, String> EMPTY_MULTI_VALUE_MAP =
        CollectionUtils.unmodifiableMultiValueMap(new LinkedMultiValueMap<>());
}
