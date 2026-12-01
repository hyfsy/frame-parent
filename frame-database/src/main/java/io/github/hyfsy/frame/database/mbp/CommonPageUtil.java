
package io.github.hyfsy.frame.database.mbp;

import io.github.hyfsy.frame.api.model.*;

/**
 * 考虑到page这块规范还不明确，功能暂时放这里
 */
@Deprecated
public class CommonPageUtil {

    @Deprecated
    public static <T> CommonPage<T> of(PageQuery pageQuery) {
        return CommonPage.of(pageQuery.getPageNum().intValue(), pageQuery.getPageSize().intValue());
    }

    @Deprecated
    public static <T> CommonPage<T> of(PageQueryV2 pageQueryV2) {
        return CommonPage.of(pageQueryV2.getPageNum(), pageQueryV2.getPageSize());
    }

    @Deprecated
    public static <T> PageResponse<T> toPageResponse(CommonPage<T> page) {
        return PageResponse.success(page.getRecords(), (int)page.getTotal(), (int)page.getCurrent(),
            (int)page.getSize());
    }

    @Deprecated
    public static <T> PageResponseV2<T> toPageResponseV2(CommonPage<T> page) {
        return PageResponseV2.success(page.getRecords(), (int)page.getTotal(), (int)page.getCurrent(),
            (int)page.getSize());
    }

    @Deprecated
    public static <T> CommonPage<T> of(PageResponse<T> response) {
        CommonPage<T> page = CommonPage.of(response.getPageNum(), response.getPageSize());
        page.setTotal(response.getTotal());
        page.setRecords(response.getData());
        return page;
    }

    @Deprecated
    public static <T> CommonPage<T> of(PageResponseV2<T> responseV2) {
        CommonPage<T> page = CommonPage.of(responseV2.getPageNum(), responseV2.getPageSize());
        page.setTotal(responseV2.getTotal());
        page.setRecords(responseV2.getData());
        return page;
    }

    // public static <T> Page<T> toPage(CommonPage<T> page) {
    // return new Page<T>().setPageSize((int)page.getSize()).setPageNum((int)page.getCurrent())
    // .setTotal((int)page.getTotal()).setData(page.getRecords());
    // }
    //
    // public static <T> CommonPage<T> of(Page<T> page) {
    // CommonPage<T> p = CommonPage.of(page.getPageNum(), page.getPageSize());
    // p.setTotal(p.getTotal());
    // p.setRecords(p.getRecords());
    // return p;
    // }
}
