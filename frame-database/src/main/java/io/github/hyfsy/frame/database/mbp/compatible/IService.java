
package io.github.hyfsy.frame.database.mbp.compatible;

import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 调整低版本不方便的地方
 */
public interface IService<T> extends com.baomidou.mybatisplus.extension.service.IService<T> {

    @SuppressWarnings("unchecked")
    default <P extends IPage<T>> P pages(P page, Wrapper<T> queryWrapper) {
        return (P)page(page, queryWrapper);
    }

    @SuppressWarnings("unchecked")
    default <P extends IPage<Map<String, Object>>> P mapPages(P page, Wrapper<T> queryWrapper) {
        return (P)pageMaps((IPage<T>)page, queryWrapper);
    }

    /**
     * @deprecated {@link #pages(IPage, Wrapper)}
     */
    @Deprecated
    @Override
    IPage<T> page(IPage<T> page, Wrapper<T> queryWrapper);

    /**
     * @deprecated {@link #mapPages(IPage, Wrapper)}
     */
    @Deprecated
    @Override
    IPage<Map<String, Object>> pageMaps(IPage<T> page, Wrapper<T> queryWrapper);
}
