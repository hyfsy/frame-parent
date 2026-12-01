

package io.github.hyfsy.frame.api.docs.constant;

import org.springframework.util.AntPathMatcher;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class OpenApiConstant {

    public static final String DEFAULT_GROUP = "---";

    public static final String API_DOCS_DEFAULT_SERVICE = AntPathMatcher.DEFAULT_PATH_SEPARATOR + DEFAULT_GROUP;

    public static final String API_DOCS_MATCH_PATH = "/**";

    public static final String API_DOCS_EXT = "/ext";

    // @DiscoveryLocatorProperties#urlExpression
    public static final String SUPPORT_SCHEME = "lb";

    public static final String WEBJARS_VISIT_PREFIX = "/webjars/**";

    public static final String KNIFE4J_VISIT_PREFIX = "/knife4j/**";
    public static final String KNIFE4J_INDEX_PAGE = "doc.html";

}
