package com.example.shop.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录校验：未登录访问购物车、结算、订单相关地址时，跳转到登录页，
 * 并把原地址放进 redirect 参数，登录成功后回跳。
 *
 * <p>后续阶段（P4 下单）会自动受这个 Filter 保护。</p>
 */
@WebFilter(filterName = "authFilter",
        urlPatterns = {"/cart", "/cart/*", "/checkout", "/order", "/order/*", "/orders", "/mail", "/mail/*"})
public class AuthFilter implements Filter {

    /**
     * 放行已登录请求；未登录则重定向到登录页并记录原地址。
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 从 Session 判断是否已登录（不创建新会话）
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response);
            return;
        }

        // 记录原地址（去掉 context path），登录后回跳
        String target = req.getRequestURI().substring(req.getContextPath().length());
        if (req.getQueryString() != null && !req.getQueryString().isEmpty()) {
            target += "?" + req.getQueryString();
        }
        // 加购/改数量/删除都是 POST，登录后无法重放，统一回跳到购物车页
        if (target.startsWith("/cart/")) {
            target = "/cart";
        }

        // 目标地址要做 URL 编码，避免参数中的 & ? 破坏跳转地址
        String loginUrl = req.getContextPath() + "/login?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8);
        resp.sendRedirect(loginUrl);
    }
}
