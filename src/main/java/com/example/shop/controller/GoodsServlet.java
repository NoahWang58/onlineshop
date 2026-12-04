package com.example.shop.controller;

import com.example.shop.dao.ProductDao;
import com.example.shop.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 商品列表控制器：GET /goods。
 *
 * <p>只负责取参数、调 DAO、塞 attribute、转发视图；业务规则后续放进 Service。</p>
 */
@WebServlet(name = "goodsServlet", urlPatterns = "/goods")
public class GoodsServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/goods_list.jsp";

    private final ProductDao productDao = new ProductDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Product> products = productDao.findAll();
            req.setAttribute("products", products);
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            // 查询失败交给容器统一处理，避免把 SQL 细节暴露到页面
            throw new ServletException("查询商品列表失败", e);
        }
    }
}
