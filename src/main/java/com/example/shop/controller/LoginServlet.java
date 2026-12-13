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

    /** 登录视图路径。 */
    private static final String VIEW = "/WEB-INF/views/login.jsp";

    private final UserService userService = new UserService();
    private final CartService cartService = new CartService();

    /**
     * 显示登录页。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    /**
     * 处理登录提交。
     *
     * <p>校验通过后：销毁旧会话（防会话固定）→ 新建会话 → 写入用户、角色、购物车件数 →
     * 跳转到 redirect 指定的站内地址或商品列表。</p>
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userService.login(username, password);
            if (user == null) {
                // 统一提示，不区分“用户不存在”和“密码错误”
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
     * 计算登录成功后的跳转地址。
     *
     * <p>只接受以 “/” 开头的站内相对路径，且不能是 “//” 形式的协议相对地址，
     * 防止把用户重定向到外部站点（开放重定向）。</p>
     */
    private String safeRedirect(HttpServletRequest req) {
        String redirect = req.getParameter("redirect");
        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
            return req.getContextPath() + redirect;
        }
        return req.getContextPath() + "/products";
    }
}
