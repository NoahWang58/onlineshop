package com.example.shop.controller;

import com.example.shop.exception.ValidationException;
import com.example.shop.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * 注册：GET 显示表单，POST 处理提交。
 *
 * <p>校验失败时把错误信息和已填内容放回 request，转发回表单页；
 * 成功则重定向到登录页（PRG，避免刷新重复提交）。</p>
 */
@WebServlet(name = "registerServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

    /** 注册视图路径。 */
    private static final String VIEW = "/WEB-INF/views/register.jsp";

    private final UserService userService = new UserService();

    /**
     * 显示注册页。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    /**
     * 处理注册提交：取参数 → 调 Service 校验并写库 → 成功跳登录页，失败回填表单。
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            userService.register(username, email, password, confirmPassword);
            // 注册成功不自动登录，跳到登录页并带上成功标记
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (ValidationException e) {
            // 用户输入问题：回到表单，保留已填的用户名和邮箱
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("注册失败", e);
        }
    }
}
