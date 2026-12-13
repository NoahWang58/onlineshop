package com.example.shop.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 注销：销毁会话后回到商品列表。
 *
 * <p>当前用 GET 实现，严格来说存在 CSRF 风险，P9 阶段会改成 POST + CSRF token。</p>
 */
@WebServlet(name = "logoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

    /**
     * 处理注销请求：会话存在则销毁，然后重定向到商品列表。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            // 让当前 session 及其中保存的登录信息全部失效
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/products");
    }
}
