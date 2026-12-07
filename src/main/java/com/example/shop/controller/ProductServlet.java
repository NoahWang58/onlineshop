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
 *   <li>GET /products?keyword=&page=　商品列表（搜索 + 分页）</li>
 *   <li>GET /product?id=　　　　　　 商品详情</li>
 * </ul>
 */
@WebServlet(name = "productServlet", urlPatterns = {"/products", "/product"})
public class ProductServlet extends HttpServlet {

    private static final int PAGE_SIZE = 8;
    private static final String LIST_VIEW = "/WEB-INF/views/product_list.jsp";
    private static final String DETAIL_VIEW = "/WEB-INF/views/product_detail.jsp";

    private final ProductDao productDao = new ProductDao();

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

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 关键词统一 trim，null 转成空串，避免 SQL 里出现 "%null%"
        String keyword = trimToEmpty(req.getParameter("keyword"));
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));

        try {
            long total = productDao.count(keyword);
            int totalPages = (int) ((total + PAGE_SIZE - 1) / PAGE_SIZE);
            if (totalPages > 0 && page > totalPages) {
                // 页码越界（例如手工输入 page=99）时回到最后一页，避免出现空白列表
                page = totalPages;
            }
            // 先算 offset 再查数据：offset = (页码 - 1) * 每页条数
            int offset = (page - 1) * PAGE_SIZE;
            List<Product> products = productDao.search(keyword, offset, PAGE_SIZE);

            req.setAttribute("result", new PageResult<>(products, page, PAGE_SIZE, total));
            req.setAttribute("keyword", keyword);
            req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询商品列表失败", e);
        }
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long id = parseLong(req.getParameter("id"), -1L);
        if (id <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "商品 id 不合法");
            return;
        }
        try {
            Product product = productDao.findById(id);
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

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
