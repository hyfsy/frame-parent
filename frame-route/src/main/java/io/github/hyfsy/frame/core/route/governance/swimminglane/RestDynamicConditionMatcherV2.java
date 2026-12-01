
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import io.github.hyfsy.frame.core.route.governance.DynamicConditionMatcher;

public interface RestDynamicConditionMatcherV2 extends DynamicConditionMatcher<RouteRequest> {
    String getDynamicTag(RouteRequest request);
}
