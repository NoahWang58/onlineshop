package com.example.shop.servlet;

import com.example.shop.exception.ValidationException;
import com.example.shop.model.CartItem;
import com.example.shop.model.Order;
import com.example.shop.model.User;
import com.example.shop.service.CartService;
import com.example.shop.service.OrderService;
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
 * 结算控制器：
 * <ul>
 *   <li>GET  /checkout　　　 结算页：购物车清单 + 收货信息表单</li>
 *   <li>POST /order/create　 提交订单（事务）</li>
 * </ul>
 *
 * <p>未登录会被 AuthFilter 拦截；下单成功后跳到支付页。</p>
 */
@WebServlet(name = "checkoutServlet", urlPatterns = {"/checkout", "/order/create"})
public class CheckoutServlet extends HttpServlet {

    /** 结算视图路径。 */
    private static final String VIEW = "/WEB-INF/views/checkout.jsp";

    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();

    /**
     * GET：显示结算页；直接访问 /order/create 时重定向回结算页。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!"/checkout".equals(req.getServletPath())) {
            resp.sendRedirect(req.getContextPath() + "/checkout");
            return;
        }
        showCheckout(req, resp);
    }

    /**
     * POST：创建订单。
     *
     * <p>成功后清空 Session 角标并跳到支付页；校验失败则带着错误信息和已填内容回到结算页。</p>
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcheckout");
            return;
        }

        String receiverName = req.getParameter("receiverName");
        String receiverPhone = req.getParameter("receiverPhone");
        String receiverAddress = req.getParameter("receiverAddress");
        String remark = req.getParameter("remark");

        try {
            Order order = orderService.createOrder(
                    user.getId(), receiverName, receiverPhone, receiverAddress, remark);
            // 下单后购物车已清空，角标同步为 0
            req.getSession().setAttribute("cartCount", 0);
            resp.sendRedirect(req.getContextPath() + "/order/pay?orderNo="
                    + java.net.URLEncoder.encode(order.getOrderNo(), java.nio.charset.StandardCharsets.UTF_8));
        } catch (ValidationException e) {
            // 业务校验失败：回填用户填写的内容，转发回结算页
            req.setAttribute("error", e.getMessage());
            req.setAttribute("receiverName", receiverName);
            req.setAttribute("receiverPhone", receiverPhone);
            req.setAttribute("receiverAddress", receiverAddress);
            req.setAttribute("remark", remark);
            loadCart(req, user.getId());
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("创建订单失败", e);
        }
    }

    /**
     * 查询购物车并转发到结算页；购物车为空时回到购物车页。
     */
    private void showCheckout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcheckout");
            return;
        }
        try {
            List<CartItem> items = cartService.list(user.getId());
            if (items.isEmpty()) {
                // 空购物车不能结算，回购物车页
                flash(req.getSession(), "danger", "购物车为空，无法结算");
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }
            req.setAttribute("items", items);
            req.setAttribute("cartTotal", sum(items));
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询购物车失败", e);
        }
    }

    /**
     * 把购物车列表放入 request 并计算合计（校验失败回填页面时使用）。
     */
    private void loadCart(HttpServletRequest req, long userId) throws ServletException {
        try {
            List<CartItem> items = cartService.list(userId);
            req.setAttribute("items", items);
            req.setAttribute("cartTotal", sum(items));
        } catch (SQLException e) {
            throw new ServletException("查询购物车失败", e);
        }
    }

    /**
     * 累加购物车各项小计。
     */
    private BigDecimal sum(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /**
     * 写一次性提示信息（由 cart.jsp 或结算页显示后清除）。
     */
    private void flash(HttpSession session, String type, String message) {
        session.setAttribute("cartFlashType", type);
        session.setAttribute("cartFlash", message);
    }

    /**
     * 从 Session 取当前登录用户，未登录返回 null。
     */
    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }
}
