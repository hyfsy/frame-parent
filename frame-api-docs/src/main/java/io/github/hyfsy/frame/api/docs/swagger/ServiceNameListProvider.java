

package io.github.hyfsy.frame.api.docs.swagger;

import java.util.List;

/**
 * @author hyf
 * @since 1.0.0
 */
public interface ServiceNameListProvider {

    /**
     * 获取服务名列表
     *
     * @return 服务名列表
     */
    List<String> get();

    /**
     * 获取服务名列表-不包含自己
     *
     * @return 服务名列表-不包含自己
     */
    List<String> getWithoutSelf();

}
