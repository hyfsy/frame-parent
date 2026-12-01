
package io.github.hyfsy.frame.api.model;

import javax.validation.constraints.NotNull;

/**
 * @deprecated {@link PageQueryV2}
 */
@Deprecated
public abstract class PageQuery extends Query {

    private static final long serialVersionUID = 1L;

    @NotNull
    private Long pageNum = 1L;
    @NotNull
    private Long pageSize = 10L;

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
    }
}
