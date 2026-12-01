
package io.github.hyfsy.frame.database.mbp;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.github.hyfsy.frame.api.model.Page;
import io.github.hyfsy.frame.api.model.PageQuery;
import io.github.hyfsy.frame.api.model.PageQueryV2;

public class CommonPage<T> extends com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> {

    private Page<T> page;

    @Deprecated
    public CommonPage() {}

    @Deprecated
    public CommonPage(long current, long size) {
        super(current, size);
    }

    @Deprecated
    public CommonPage(long current, long size, long total) {
        super(current, size, total);
    }

    public static <T> CommonPage<T> of(int pageNum, int pageSize) {
        if (pageNum <= 0 || pageSize <= 0) {
            throw new IllegalArgumentException("pageNo and pageSize must be greater than zero");
        }
        return new CommonPage<>(pageNum, pageSize);
    }

    @Deprecated
    public static <T> CommonPage<T> of(PageQuery pageQuery) {
        return of(pageQuery.getPageNum().intValue(), pageQuery.getPageSize().intValue());
    }

    public static <T> CommonPage<T> of(PageQueryV2 pageQueryV2) {
        return of(pageQueryV2.getPageNum(), pageQueryV2.getPageSize());
    }

    public static <T, R> CommonPage<R> of(Page<T> page) {
        CommonPage<R> commonPage = of(page.getPageNum(), page.getPageSize());
        commonPage.setTotal(page.getTotal());
        // commonPage.setRecords((List<R>) page.getData());
        // ref
        commonPage.page = (Page<R>)page;
        return commonPage;
    }

    @Override
    public CommonPage<T> setTotal(long total) {
        super.setTotal(total);
        if (page != null) {
            page.setTotal((int)total);
        }
        return this;
    }

    @Override
    public CommonPage<T> setRecords(List<T> records) {
        super.setRecords(records);
        if (page != null) {
            page.setData(records);
        }
        return this;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> CommonPage<R> map(Function<? super T, ? extends R> mapper) {
        if (CollectionUtils.isNotEmpty(getRecords())) {
            List converted = getRecords().stream().map(mapper).collect(Collectors.toList());
            setRecords(converted);
        }
        return (CommonPage<R>)this;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> CommonPage<R> mapAll(Function<List<? super T>, List<? extends R>> mapper) {
        if (CollectionUtils.isNotEmpty(getRecords())) {
            List converted = mapper.apply(getRecords());
            setRecords(converted);
        }
        return (CommonPage<R>)this;
    }

    public CommonPage<T> forEach(Consumer<? super T> consumer) {
        if (CollectionUtils.isNotEmpty(getRecords())) {
            getRecords().forEach(consumer);
        }
        return this;
    }

    public Page<T> toPage() {
        if (page != null) {
            return page;
        }
        Page<T> page = new Page<>();
        page.setPageNum((int)getCurrent());
        page.setPageSize((int)getSize());
        page.setTotal((int)getTotal());
        page.setData(getRecords());
        return page;
    }
}
