
package io.github.hyfsy.frame.database.mbp.compatible;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;

/**
 * 调整低版本不方便的地方
 */
public abstract class Model<T extends Model<T>> extends com.baomidou.mybatisplus.extension.activerecord.Model<T> {

    @SuppressWarnings("unchecked")
    public <P extends IPage<T>> P pages(P page, @Param(Constants.WRAPPER) Wrapper<T> queryWrapper) {
        return (P)selectPage(page, queryWrapper);
    }

    /**
     * @deprecated {@link #pages(IPage, Wrapper)}
     */
    @Deprecated
    @Override
    public IPage<T> selectPage(IPage<T> page, Wrapper<T> wrapper) {
        return super.selectPage(page, wrapper);
    }
}
