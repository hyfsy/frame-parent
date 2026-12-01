
package io.github.hyfsy.frame.api.model;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Page<T> {

    public static final int DEFAULT_PAGE_NUM = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;

    private int pageNum = DEFAULT_PAGE_NUM;
    private int pageSize = DEFAULT_PAGE_SIZE;
    private int total;
    private List<T> data;

    @Deprecated
    public static <T> Page<T> of(PageQuery pageQuery) {
        Page<T> page = new Page<>();
        page.setPageNum(pageQuery.getPageNum().intValue());
        page.setPageSize(pageQuery.getPageSize().intValue());
        return page;
    }

    public static <T> Page<T> of(PageQueryV2 pageQueryV2) {
        Page<T> page = new Page<>();
        page.setPageNum(pageQueryV2.getPageNum());
        page.setPageSize(pageQueryV2.getPageSize());
        return page;
    }

    @Deprecated
    public static <T> Page<T> of(PageResponse<T> response) {
        Page<T> page = new Page<>();
        page.setPageNum(response.getPageNum());
        page.setPageSize(response.getPageSize());
        page.setTotal(response.getTotal());
        page.setData(response.getData());
        return page;
    }

    public static <T> Page<T> of(PageResponseV2<T> responseV2) {
        Page<T> page = new Page<>();
        page.setPageNum(responseV2.getPageNum());
        page.setPageSize(responseV2.getPageSize());
        page.setTotal(responseV2.getTotal());
        page.setData(responseV2.getData());
        return page;
    }

    public static <T> List<T> split(List<T> list, int pageNum, int pageSize) {
        int start = (pageNum - 1) * pageSize;
        return list.subList(start, Math.min(start + pageSize, list.size()));
    }

    public int getPageNum() {
        return pageNum;
    }

    public Page<T> setPageNum(int pageNum) {
        this.pageNum = pageNum;
        return getThis();
    }

    public int getPageSize() {
        return pageSize;
    }

    public Page<T> setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return getThis();
    }

    public int getTotal() {
        return total;
    }

    public Page<T> setTotal(int total) {
        this.total = total;
        return getThis();
    }

    public List<T> getData() {
        return data;
    }

    public Page<T> setData(List<T> data) {
        this.data = data;
        return getThis();
    }

    protected Page<T> getThis() {
        return this;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> Page<R> map(Function<T, R> mapper) {
        if (getData() != null && !getData().isEmpty()) {
            List converted = getData().stream().map(mapper).collect(Collectors.toList());
            setData(converted);
        }
        return (Page<R>)getThis();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <R> Page<R> mapAll(Function<List<T>, List<R>> mapper) {
        if (getData() != null && !getData().isEmpty()) {
            List converted = mapper.apply(getData());
            setData(converted);
        }
        return (Page<R>)getThis();
    }

    public Page<T> forEach(Consumer<T> consumer) {
        if (getData() != null && !getData().isEmpty()) {
            getData().forEach(consumer);
        }
        return getThis();
    }

    @Deprecated
    public PageResponse<T> toPageResponse() {
        return PageResponse.success(getData(), getTotal(), getPageNum(), getPageSize());
    }

    public PageResponseV2<T> toPageResponseV2() {
        return PageResponseV2.success(getData(), getTotal(), getPageNum(), getPageSize());
    }

}
