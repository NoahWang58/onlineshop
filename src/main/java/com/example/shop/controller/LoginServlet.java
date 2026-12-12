package com.example.shop.controller;

import com.example.shop.model.User;
import com.example.shop.service.CartService;
import com.example.shop.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * 登录：GET 显示表单，POST 校验并建立会话。
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/login.jsp";

    private final UserService userService = new UserService();
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userService.login(username, password);
            if (user == null) {
                req.setAttribute("error", "用户名或密码错误");
                req.setAttribute("username", username);
                req.getRequestDispatcher(VIEW).forward(req, resp);
                return;
            }

            // 防会话固定攻击：登录成功后丢弃旧会话，重新生成 session id
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("role", user.getRole());
            // 登录后立刻把购物车件数放进 session，导航栏角标才是对的
            session.setAttribute("cartCount", cartService.count(user.getId()));

            resp.sendRedirect(safeRedirect(req));
        } catch (SQLException e) {
            throw new ServletException("登录失败", e);
        }
    }

    /**
     * 登录后回跳：只接受站内相对路径，防止把用户重定向到外部站点（开放重定向）。
     */
    private String safeRedirect(HttpServletRequest req) {
        String redirect = req.getParameter("redirect");
        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
            return req.getContextPath() + redirect;
        }
        return req.getContextPath() + "/products";
    }
}
