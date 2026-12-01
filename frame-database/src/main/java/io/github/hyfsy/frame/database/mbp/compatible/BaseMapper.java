
package io.github.hyfsy.frame.database.mbp.compatible;

import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;

/**
 * 调整低版本不方便的地方
 */
public interface BaseMapper<T> extends com.baomidou.mybatisplus.core.mapper.BaseMapper<T> {

    @SuppressWarnings("unchecked")
    default <P extends IPage<T>> P pages(P page, @Param(Constants.WRAPPER) Wrapper<T> queryWrapper) {
        return (P)selectPage(page, queryWrapper);
    }

    @SuppressWarnings("unchecked")
    default <P extends IPage<Map<String, Object>>> P mapPages(P page,
        @Param(Constants.WRAPPER) Wrapper<T> queryWrapper) {
        return (P)selectMapsPage((IPage<T>)page, queryWrapper);
    }

    /**
     * @deprecated {@link #pages(IPage, Wrapper)}
     */
    @Deprecated
    @Override
    IPage<T> selectPage(IPage<T> page, @Param(Constants.WRAPPER) Wrapper<T> queryWrapper);

    /**
     * @deprecated {@link #mapPages(IPage, Wrapper)}
     */
    @Deprecated
    @Override
    IPage<Map<String, Object>> selectMapsPage(IPage<T> page, @Param(Constants.WRAPPER) Wrapper<T> queryWrapper);
}
