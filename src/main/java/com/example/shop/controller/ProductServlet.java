package com.example.shop.controller;

import com.example.shop.dao.ProductDao;
import com.example.shop.model.Product;
import com.example.shop.util.PageResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 商品控制器：
 * <ul>
 *   <li>GET /products?keyword=&amp;page=　商品列表（搜索 + 分页）</li>
 *   <li>GET /product?id=　　　　　　 商品详情</li>
 * </ul>
 *
 * <p>一个 Servlet 处理两个地址，通过 getServletPath() 区分。</p>
 */
@WebServlet(name = "productServlet", urlPatterns = {"/products", "/product"})
public class ProductServlet extends HttpServlet {

    /** 每页条数，固定 8 条。 */
    private static final int PAGE_SIZE = 8;
    /** 列表视图路径。 */
    private static final String LIST_VIEW = "/WEB-INF/views/product_list.jsp";
    /** 详情视图路径。 */
    private static final String DETAIL_VIEW = "/WEB-INF/views/product_detail.jsp";

    private final ProductDao productDao = new ProductDao();

    /**
     * 根据请求路径分发：/product 走详情，其余走列表。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/product".equals(path)) {
            showDetail(req, resp);
        } else {
            showList(req, resp);
        }
    }

    /**
     * 商品列表：解析关键词和页码 → 统计总数 → 计算偏移量 → 查询当前页 → 转发视图。
     *
     * <p>页码做了容错：非数字按第 1 页，超出总页数回到最后一页。</p>
     */
    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 关键词统一 trim，null 转成空串，避免 SQL 里出现 "%null%"
        String keyword = trimToEmpty(req.getParameter("keyword"));
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));

        try {
            // 1. 先查总数，用于算总页数和分页条
            long total = productDao.count(keyword);
            // 根据商品数计算需要的总页数
            int totalPages = (int) ((total + PAGE_SIZE - 1) / PAGE_SIZE);
            if (totalPages > 0 && page > totalPages) {
                // 页码越界（例如手工输入 page=99）时回到最后一页，避免出现空白列表
                page = totalPages;
            }
            // 2. 计算偏移量：offset = (页码 - 1) * 每页条数
            int offset = (page - 1) * PAGE_SIZE;
            List<Product> products = productDao.search(keyword, offset, PAGE_SIZE);

            // 3. 结果、关键词、分页信息放入 request，交给 JSP 渲染
            req.setAttribute("result", new PageResult<>(products, page, PAGE_SIZE, total));
            req.setAttribute("keyword", keyword);
            req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询商品列表失败", e);
        }
    }

    /**
     * 商品详情：校验 id → 查询商品 → 不存在返回 404 → 转发视图。
     */
    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = parseLong(req.getParameter("id"), -1L);
        // id 缺失、非数字或小于等于 0，都属于非法请求
        if (id <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "商品 id 不合法");
            return;
        }
        try {
            Product product = productDao.findById(id);
            // 查不到时返回 404，而不是渲染空页面
            if (product == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "商品不存在");
                return;
            }
            req.setAttribute("product", product);
            req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询商品详情失败", e);
        }
    }

    /**
     * 把字符串解析为 int，解析失败返回默认值。
     */
    private int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 把字符串解析为 long，解析失败返回默认值。
     */
    private long parseLong(String value, long defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 把 null 转成空串，并去掉首尾空格。
     */
    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
