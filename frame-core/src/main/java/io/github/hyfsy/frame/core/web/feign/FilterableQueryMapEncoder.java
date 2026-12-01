
package io.github.hyfsy.frame.core.web.feign;

import java.util.List;
import java.util.Map;

import feign.QueryMapEncoder;
import feign.querymap.BeanQueryMapEncoder;

public class FilterableQueryMapEncoder extends BeanQueryMapEncoder {

    private final List<String> blockList;
    private final QueryMapEncoder delegate;

    public FilterableQueryMapEncoder(List<String> blockList, QueryMapEncoder delegate) {
        this.blockList = blockList;
        this.delegate = delegate;
    }

    @Override
    public Map<String, Object> encode(Object object) {
        Map<String, Object> queryMap;
        if (delegate != null) {
            queryMap = delegate.encode(object);
        } else {
            queryMap = super.encode(object);
        }

        blockList.forEach(queryMap::remove);
        return queryMap;
    }
}
