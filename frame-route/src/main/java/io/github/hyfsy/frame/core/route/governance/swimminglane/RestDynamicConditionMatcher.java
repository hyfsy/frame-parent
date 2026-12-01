
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import io.github.hyfsy.frame.core.route.governance.DynamicConditionMatcher;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

/**
 * @deprecated {@link RestDynamicConditionMatcherV2}
 */
@Deprecated
public interface RestDynamicConditionMatcher extends DynamicConditionMatcher<RequestContextProvider> {
    String getDynamicTag(RequestContextProvider requestContextProvider);
}
