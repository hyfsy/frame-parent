
package io.github.hyfsy.frame.examples.service.dep;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.swimminglane.RestDynamicConditionMatcher;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

/**
 * 自定义与token内用户匹配的请求
 *
 * @deprecated {@link AccountSwimmingLaneFilter}
 */
@Deprecated
public class AccountRestConditionMatcher implements RestDynamicConditionMatcher {

    @Autowired
    private ServiceMetadata serviceMetadata;

    @Override
    public boolean match(RequestContextProvider requestContextProvider) {
        String dynamicTag = getDynamicTag(requestContextProvider);
        return StringUtils.hasText(dynamicTag);
    }

    @Override
    public String getDynamicTag(RequestContextProvider requestContextProvider) {
        RouteData routeData = RouteDataBinder.getRouteData();
        if (StringUtils.hasText(routeData.getTag())) {
            return routeData.getTag();
        }
        // TODO 兜底解析token
        String token = requestContextProvider.getHeaderFirst("token");
        if (StringUtils.hasText(token)) {
            // get account
            // set to context
        }
        // 兜底本地
        String localTag = serviceMetadata.getMetadata(RouteConstant.TAG);
        if (StringUtils.hasText(localTag)) {
            return localTag;
        }
        return null;
    }
}
