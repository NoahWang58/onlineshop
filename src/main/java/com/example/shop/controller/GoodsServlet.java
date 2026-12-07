package com.example.shop.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 兼容旧地址：P0 的 /goods 已由 /products 取代，这里做 302 跳转，
 * 避免收藏夹或文档里的旧链接失效。
 */
@WebServlet(name = "goodsServlet", urlPatterns = "/goods")
public class GoodsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/products");
    }
}
