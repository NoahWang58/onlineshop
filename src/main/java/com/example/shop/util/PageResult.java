package com.example.shop.util;

import java.util.List;

/**
 * 通用分页结果。
 *
 * <p>页面通过 EL 读取：${result.list}、${result.total}、${result.totalPages}、
 * ${result.page}、${result.hasPrev}、${result.startPage} 等。</p>
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    private final List<T> list;
    private final int page;
    private final int size;
    private final long total;
    private final int totalPages;
    private final int startPage;
    private final int endPage;

    public PageResult(List<T> list, int page, int size, long total) {
        this.list = list;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = size <= 0 ? 0 : (int) ((total + size - 1) / size);

        // 页码窗口：当前页前后各两页，最多显示 5 个页码
        int start = Math.max(1, page - 2);
        int end = Math.min(Math.max(totalPages, 1), start + 4);
        start = Math.max(1, end - 4);
        this.startPage = start;
        this.endPage = end;
    }

    public List<T> getList() {
        return list;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getStartPage() {
        return startPage;
    }

    public int getEndPage() {
        return endPage;
    }

    public boolean isHasPrev() {
        return page > 1;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }

    /**
     * 当前页第一条记录在列表中的序号（用于“第 x-y 条”展示）。
     */
    public long getFromIndex() {
        return total == 0 ? 0 : (long) (page - 1) * size + 1;
    }

    /**
     * 当前页最后一条记录的序号。
     */
    public long getToIndex() {
        return Math.min((long) page * size, total);
    }
}
