
package io.github.hyfsy.frame.api.model;

import javax.validation.constraints.Positive;

public abstract class PageQueryV2 extends Query {

    private static final long serialVersionUID = 1L;

    @Positive
    private int pageNum = 1;
    @Positive
    private int pageSize = 10;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
