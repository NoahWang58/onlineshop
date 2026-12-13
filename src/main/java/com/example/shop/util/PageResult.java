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

    /** 当前页数据。 */
    private final List<T> list;
    /** 当前页码（从 1 开始）。 */
    private final int page;
    /** 每页条数。 */
    private final int size;
    /** 符合条件的总记录数。 */
    private final long total;
    /** 总页数（向上取整）。 */
    private final int totalPages;
    /** 页码窗口的起始页。 */
    private final int startPage;
    /** 页码窗口的结束页。 */
    private final int endPage;

    /**
     * 构造分页结果，同时计算总页数和页码窗口。
     *
     * <p>页码窗口以当前页为中心，最多显示 5 个页码，并保证不越界。</p>
     *
     * @param list  当前页数据
     * @param page  当前页码
     * @param size  每页条数
     * @param total 总记录数
     */
    public PageResult(List<T> list, int page, int size, long total) {
        this.list = list;
        this.page = page;
        this.size = size;
        this.total = total;
        // 向上取整：20 条 / 每页 8 条 = 3 页
        this.totalPages = size <= 0 ? 0 : (int) ((total + size - 1) / size);

        // 页码窗口：当前页前后各两页，最多 5 个页码
        int start = Math.max(1, page - 2);
        int end = Math.min(Math.max(totalPages, 1), start + 4);
        start = Math.max(1, end - 4);
        this.startPage = start;
        this.endPage = end;
    }

    /**
     * 获取当前页数据。
     */
    public List<T> getList() {
        return list;
    }

    /**
     * 获取当前页码。
     */
    public int getPage() {
        return page;
    }

    /**
     * 获取每页条数。
     */
    public int getSize() {
        return size;
    }

    /**
     * 获取总记录数。
     */
    public long getTotal() {
        return total;
    }

    /**
     * 获取总页数。
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * 获取页码窗口的起始页。
     */
    public int getStartPage() {
        return startPage;
    }

    /**
     * 获取页码窗口的结束页。
     */
    public int getEndPage() {
        return endPage;
    }

    /**
     * 是否存在上一页（JSP 中通过 ${result.hasPrev} 调用）。
     */
    public boolean isHasPrev() {
        return page > 1;
    }

    /**
     * 是否存在下一页（JSP 中通过 ${result.hasNext} 调用）。
     */
    public boolean isHasNext() {
        return page < totalPages;
    }

    /**
     * 当前页第一条记录在全部结果中的序号，用于“第 x-y 条”展示。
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
