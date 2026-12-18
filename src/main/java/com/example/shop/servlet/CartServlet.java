package com.example.shop.servlet;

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

    /** 购物车视图路径。 */
    private static final String VIEW = "/WEB-INF/views/cart.jsp";

    private final CartService cartService = new CartService();

    /**
     * GET 只允许 /cart；直接访问 /cart/add 等地址时重定向回购物车，避免 405。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String uri = req.getRequestURI();          // 含 contextPath
        String target = req.getContextPath() + "/cart";
        if (!target.equals(uri)) {
            resp.sendRedirect(target);
            return;
        }
        showCart(req, resp);
    }

    /**
     * 处理加购、改数量、删除三个 POST 请求。
     *
     * <p>流程：取当前用户 → 解析参数 → 调 Service → 记录提示信息 →
     * 同步角标 → 重定向回购物车页（PRG）。</p>
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 正常情况下 AuthFilter 已保证登录，这里再兜底一次
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcart");
            return;
        }

        String path = req.getServletPath();
        long productId = parseLong(req.getParameter("productId"), -1L);
        int quantity = parseInt(req.getParameter("quantity"), 1);

        try {
            // 按 URL 分发到对应的业务方法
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
            // 库存不足、商品不存在等业务错误：作为红色提示显示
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

    /**
     * 渲染购物车页面：查询列表 → 累加合计 → 同步角标 → 转发视图。
     */
    private void showCart(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fcart");
            return;
        }
        try {
            List<CartItem> items = cartService.list(user.getId());
            // 逐项累加小计，得到购物车总金额
            BigDecimal total = BigDecimal.ZERO;
            for (CartItem item : items) {
                total = total.add(item.getSubtotal());
            }
            req.setAttribute("items", items);
            req.setAttribute("cartTotal", total);
            // 每次进入购物车都重新统计角标，避免和数据库不一致
            refreshCartCount(req.getSession(), user.getId());
            req.getRequestDispatcher(VIEW).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询购物车失败", e);
        }
    }

    /**
     * 重新统计购物车件数并写入 Session，供导航栏角标使用。
     */
    private void refreshCartCount(HttpSession session, long userId) throws SQLException {
        session.setAttribute("cartCount", cartService.count(userId));
    }

    /**
     * 写入一次性提示信息，页面显示后立即从 Session 移除。
     *
     * @param type success / danger，对应 Bootstrap 的 alert 样式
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

    /**
     * 把字符串解析为 long，解析失败返回默认值。
     */
    private long parseLong(String value, long defaultValue) {
        try {
            return value == null ? defaultValue : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 把字符串解析为 int，解析失败返回默认值。
     */
    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
