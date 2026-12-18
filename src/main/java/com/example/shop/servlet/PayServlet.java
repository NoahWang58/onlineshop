package com.example.shop.servlet;

import com.example.shop.exception.ValidationException;
import com.example.shop.model.EmailLog;
import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import com.example.shop.model.User;
import com.example.shop.service.MailService;
import com.example.shop.service.OrderService;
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
 * 支付控制器（模拟支付）：
 * <ul>
 *   <li>GET  /order/pay?orderNo=　　　 支付页</li>
 *   <li>POST /order/pay　　　　　　　　确认支付</li>
 *   <li>GET  /order/success?orderNo=　 支付成功页</li>
 * </ul>
 */
@WebServlet(name = "payServlet", urlPatterns = {"/order/pay", "/order/success"})
public class PayServlet extends HttpServlet {

    /** 支付页视图。 */
    private static final String PAY_VIEW = "/WEB-INF/views/pay.jsp";
    /** 成功页视图。 */
    private static final String SUCCESS_VIEW = "/WEB-INF/views/order_success.jsp";

    private final OrderService orderService = new OrderService();
    private final MailService mailService = new MailService();

    /**
     * GET：/order/success 显示成功页，/order/pay 显示支付页。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fproducts");
            return;
        }
        try {
            loadOrderAndItems(req, resp, user, "/order/success".equals(req.getServletPath())
                    ? SUCCESS_VIEW : PAY_VIEW);
        } catch (SQLException e) {
            throw new ServletException("查询订单失败", e);
        }
    }

    /**
     * POST /order/pay：调用 Service 完成支付，然后跳到成功页。
     *
     * <p>支付失败（订单不存在、状态不对、重复提交）会重新加载订单并显示错误。</p>
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fproducts");
            return;
        }
        String orderNo = req.getParameter("orderNo");
        String payPassword = req.getParameter("payPassword");
        try {
            Order order = orderService.pay(user, orderNo, "MOCK", payPassword);
            resp.sendRedirect(req.getContextPath() + "/order/success?orderNo=" + order.getOrderNo());
        } catch (ValidationException e) {
            // 支付失败：把原因带回支付页
            req.setAttribute("error", e.getMessage());
            try {
                loadOrderAndItems(req, resp, user, PAY_VIEW);
            } catch (SQLException ex) {
                throw new ServletException("查询订单失败", ex);
            }
        } catch (SQLException e) {
            throw new ServletException("支付失败", e);
        }
    }

    /**
     * 按订单号加载订单和明细并转发到指定视图。
     *
     * <p>订单必须属于当前用户；不存在时返回 404，避免越权查看别人的订单。</p>
     */
    private void loadOrderAndItems(HttpServletRequest req, HttpServletResponse resp,
                                   User user, String view) throws ServletException, IOException, SQLException {
        String orderNo = req.getParameter("orderNo");
        if (orderNo == null || orderNo.isBlank()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "缺少订单号");
            return;
        }
        Order order = orderService.findOrder(user.getId(), orderNo);
        if (order == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "订单不存在");
            return;
        }
        List<OrderItem> items = orderService.findItems(order.getId());
        req.setAttribute("order", order);
        req.setAttribute("items", items);
        // 支付成功页需要展示"邮件已发送"的弹窗，取出该订单最新的邮件记录
        EmailLog email = mailService.findLatestEmail(order.getId(), user.getEmail());
        req.setAttribute("email", email);
        req.getRequestDispatcher(view).forward(req, resp);
    }

    /**
     * 从 Session 取当前登录用户，未登录返回 null。
     */
    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }
}
