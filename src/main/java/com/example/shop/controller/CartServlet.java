package com.example.shop.controller;

import com.example.shop.exception.ValidationException;
import com.example.shop.model.CartItem;
import com.example.shop.model.User;
import com.example.shop.service.CartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * 购物车控制器。
 *
 * <ul>
 *   <li>GET  /cart　　　　　 购物车页面</li>
 *   <li>POST /cart/add　　　 加入购物车</li>
 *   <li>POST /cart/update　　修改数量（数量为 0 视为删除）</li>
 *   <li>POST /cart/remove　　删除某一项</li>
 * </ul>
 *
 * <p>所有地址都被 AuthFilter 保护，未登录会先跳到登录页。
 * 操作完成后统一重定向回 /cart（PRG），避免刷新重复提交。</p>
 */
@WebServlet(name = "cartServlet",
        urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove"})
public class CartServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/cart.jsp";

    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!"/cart".equals(req.getServletPath())) {
            // 直接刷新 POST 地址时回到购物车页，避免 405
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        showCart(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcart");
            return;
        }

        String path = req.getServletPath();
        long productId = parseLong(req.getParameter("productId"), -1L);
        int quantity = parseInt(req.getParameter("quantity"), 1);

        try {
            switch (path) {
                case "/cart/add":
                    cartService.add(user.getId(), productId, quantity);
                    flash(req.getSession(), "success", "已加入购物车");
                    break;
                case "/cart/update":
                    cartService.updateQuantity(user.getId(), productId, quantity);
                    flash(req.getSession(), "success", "数量已更新");
                    break;
                case "/cart/remove":
                    cartService.remove(user.getId(), productId);
                    flash(req.getSession(), "success", "已从购物车移除");
                    break;
                default:
                    break;
            }
        } catch (ValidationException e) {
            flash(req.getSession(), "danger", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("购物车操作失败", e);
        }

        // 操作后同步导航栏角标，再重定向（PRG）
        try {
            refreshCartCount(req.getSession(), user.getId());
        } catch (SQLException e) {
            throw new ServletException("统计购物车数量失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/cart");
    }

    private void showCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcart");
            return;
        }
        try {
            List<CartItem> items = cartService.list(user.getId());
            BigDecimal total = BigDecimal.ZERO;
            for (CartItem item : items) {
                total = total.add(item.getSubtotal());
            }
            req.setAttribute("items", items);
            req.setAttribute("cartTotal", total);
            refreshCartCount(req.getSession(), user.getId());
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询购物车失败", e);
        }
    }

    private void refreshCartCount(HttpSession session, long userId) throws SQLException {
        session.setAttribute("cartCount", cartService.count(userId));
    }

    private void flash(HttpSession session, String type, String message) {
        session.setAttribute("cartFlashType", type);
        session.setAttribute("cartFlash", message);
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    private long parseLong(String value, long defaultValue) {
        try {
            return value == null ? defaultValue : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
