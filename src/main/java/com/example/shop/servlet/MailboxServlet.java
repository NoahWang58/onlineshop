package com.example.shop.servlet;

import com.example.shop.dao.EmailLogDao;
import com.example.shop.model.EmailLog;
import com.example.shop.model.User;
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
 * 站内“我的邮箱”控制器（模拟真实邮箱的收件箱）。
 *
 * <ul>
 *   <li>GET /mail　　　　　 当前用户收到的邮件列表</li>
 *   <li>GET /mail/detail　 邮件详情，只能查看自己邮箱的邮件</li>
 * </ul>
 *
 * <p>邮件记录来自 email_log 表，支付成功后由 MailService 写入。</p>
 */
@WebServlet(name = "mailboxServlet", urlPatterns = {"/mail", "/mail/detail"})
public class MailboxServlet extends HttpServlet {

    /** 邮件列表视图。 */
    private static final String LIST_VIEW = "/WEB-INF/views/mail_list.jsp";
    /** 邮件详情视图。 */
    private static final String DETAIL_VIEW = "/WEB-INF/views/mail_detail.jsp";

    private final EmailLogDao emailLogDao = new EmailLogDao();

    /**
     * GET：列表或详情。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?redirect=%2Fmail");
            return;
        }
        try {
            if ("/mail/detail".equals(req.getServletPath())) {
                showDetail(req, resp, user);
            } else {
                showList(req, resp, user);
            }
        } catch (SQLException e) {
            throw new ServletException("查询邮件失败", e);
        }
    }

    /**
     * 查询当前用户邮箱收到的全部邮件并转发列表页。
     */
    private void showList(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, SQLException {
        List<EmailLog> emails = emailLogDao.findByToEmail(user.getEmail());
        req.setAttribute("emails", emails);
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    /**
     * 按 id 查询邮件详情；只能查看收件人为当前用户邮箱的邮件。
     */
    private void showDetail(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, SQLException {
        long id = parseLong(req.getParameter("id"), -1L);
        if (id <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "邮件 id 不合法");
            return;
        }
        EmailLog email = emailLogDao.findByIdAndEmail(id, user.getEmail());
        if (email == null) {
            // 不属于当前用户邮箱，同样返回 404，避免暴露别人的邮件
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "邮件不存在");
            return;
        }
        req.setAttribute("email", email);
        req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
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
}
