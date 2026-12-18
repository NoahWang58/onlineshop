package com.example.shop.servlet;

import com.example.shop.exception.ValidationException;
import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import com.example.shop.model.OrderStatus;
import com.example.shop.model.User;
import com.example.shop.service.OrderService;
import com.example.shop.util.PageResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 我的订单控制器：
 * <ul>
 *   <li>GET  /orders　　　　　 订单列表（可按状态筛选、分页）</li>
 *   <li>GET  /order/detail　　 订单详情</li>
 *   <li>POST /order/cancel　　 取消待付款订单（回滚库存）</li>
 *   <li>POST /order/confirm　　确认收货（已发货 → 已完成）</li>
 * </ul>
 */
@WebServlet(name = "orderServlet",
        urlPatterns = {"/orders", "/order/detail", "/order/cancel", "/order/confirm"})
public class OrderServlet extends HttpServlet {

    /** 订单列表视图。 */
    private static final String LIST_VIEW = "/WEB-INF/views/order_list.jsp";
    /** 订单详情视图。 */
    private static final String DETAIL_VIEW = "/WEB-INF/views/order_detail.jsp";
    /** 每页订单数。 */
    private static final int PAGE_SIZE = 8;

    private final OrderService orderService = new OrderService();

    /**
     * GET：订单列表或详情。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Forders");
            return;
        }
        try {
            if ("/order/detail".equals(req.getServletPath())) {
                showDetail(req, resp, user);
            } else if ("/orders".equals(req.getServletPath())) {
                showList(req, resp, user);
            } else {
                resp.sendRedirect(req.getContextPath() + "/orders");
            }
        } catch (SQLException e) {
            throw new ServletException("查询订单失败", e);
        }
    }

    /**
     * POST：取消订单或确认收货，完成后回到订单详情。
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Forders");
            return;
        }
        long orderId = parseLong(req.getParameter("orderId"), -1L);
        String path = req.getServletPath();
        if (orderId <= 0) {
            flash(req.getSession(), "danger", "订单 id 不合法");
            resp.sendRedirect(req.getContextPath() + "/orders");
            return;
        }
        try {
            if ("/order/cancel".equals(path)) {
                orderService.cancelOrder(user.getId(), orderId, "用户取消");
                flash(req.getSession(), "success", "订单已取消，库存已恢复");
            } else if ("/order/confirm".equals(path)) {
                orderService.confirmReceipt(user.getId(), orderId);
                flash(req.getSession(), "success", "已确认收货");
            } else {
                resp.sendRedirect(req.getContextPath() + "/orders");
                return;
            }
        } catch (ValidationException e) {
            // 业务校验失败（状态不对等）：把原因带回详情页
            flash(req.getSession(), "danger", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("订单操作失败", e);
        }
        resp.sendRedirect(req.getContextPath() + "/order/detail?id=" + orderId);
    }

    /**
     * 订单列表：按状态筛选并分页。
     */
    private void showList(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, SQLException {
        String status = normalizeStatus(req.getParameter("status"));
        int page = Math.max(1, parseInt(req.getParameter("page"), 1));
        PageResult<Order> result = orderService.listOrders(user.getId(), status, page, PAGE_SIZE);
        req.setAttribute("result", result);
        req.setAttribute("status", status);
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    /**
     * 订单详情：只能查看自己的订单。
     */
    private void showDetail(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, SQLException {
        long orderId = parseLong(req.getParameter("id"), -1L);
        if (orderId <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "订单 id 不合法");
            return;
        }
        Order order = orderService.findOrderById(user.getId(), orderId);
        if (order == null) {
            // 订单不存在或不属于当前用户，统一返回 404
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "订单不存在");
            return;
        }
        List<OrderItem> items = orderService.findItems(order.getId());
        req.setAttribute("order", order);
        req.setAttribute("items", items);
        req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
    }

    /**
     * 状态筛选参数归一化，非法值按“全部”处理。
     */
    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "";
        }
        String value = status.trim();
        if (OrderStatus.PENDING.equals(value) || OrderStatus.PAID.equals(value)
                || OrderStatus.SHIPPED.equals(value) || OrderStatus.COMPLETED.equals(value)
                || OrderStatus.CANCELLED.equals(value)) {
            return value;
        }
        return "";
    }

    /**
     * 写一次性提示信息（列表/详情显示后清除）。
     */
    private void flash(HttpSession session, String type, String message) {
        session.setAttribute("orderFlashType", type);
        session.setAttribute("orderFlash", message);
    }

    /**
     * 从 Session 取当前登录用户，未登录返回 null。
     */
    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    /**
     * 把字符串解析为 long，失败返回默认值。
     */
    private long parseLong(String value, long defaultValue) {
        try {
            return value == null ? defaultValue : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 把字符串解析为 int，失败返回默认值。
     */
    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
