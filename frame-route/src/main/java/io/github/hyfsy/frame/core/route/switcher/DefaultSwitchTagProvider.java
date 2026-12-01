
package io.github.hyfsy.frame.core.route.switcher;

import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;

public class DefaultSwitchTagProvider implements GraceSwitcher.SwitchTagProvider {

    @Override
    public List<String> getCurrentTags() {
        RouteData routeData = RouteDataBinder.getRouteData();
        if (routeData == null) {
            return Collections.emptyList();
        }
        String tag = routeData.getTag();
        if (tag == null || RouteConstant.TAG_BASE.equals(tag)) {
            return Collections.emptyList();
        }
        return Collections.singletonList(tag);
    }
}
