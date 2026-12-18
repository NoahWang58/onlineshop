<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>支付成功 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <div class="alert alert-success">
        <strong>支付成功！</strong> 订单确认邮件已保存到站内邮箱。
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <h1 class="h5 mb-3">订单信息</h1>
            <p class="mb-1">订单号：<strong><c:out value="${order.orderNo}"/></strong></p>
            <p class="mb-1">下单时间：${order.createdAtText}</p>
            <p class="mb-1">支付时间：${order.paidAtText}</p>
            <p class="mb-1">
                状态：<span class="badge bg-success">${order.statusLabel}</span>
            </p>
            <p class="fs-4 text-danger fw-bold mb-3">
                ¥<fmt:formatNumber value="${order.totalAmount}" type="number"
                                   minFractionDigits="2" maxFractionDigits="2"/>
            </p>

            <table class="table table-sm">
                <thead class="table-light">
                <tr>
                    <th>商品</th>
                    <th class="text-end">单价</th>
                    <th class="text-center">数量</th>
                    <th class="text-end">小计</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <td><c:out value="${item.productName}"/></td>
                        <td class="text-end">
                            ¥<fmt:formatNumber value="${item.price}" type="number"
                                               minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td class="text-center">${item.quantity}</td>
                        <td class="text-end">
                            ¥<fmt:formatNumber value="${item.subtotal}" type="number"
                                               minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <a class="btn btn-primary" href="${ctx}/products">继续购物</a>
            <a class="btn btn-outline-secondary" href="${ctx}/cart">查看购物车</a>
            <a class="btn btn-outline-primary" href="${ctx}/mail">我的邮箱</a>
            <p class="text-muted small mt-3 mb-0">
                “我的订单”列表将在 P5 阶段提供。
            </p>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P4 支付成功
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<%-- 支付成功后的邮件提示弹窗：点击“查看邮件”进入站内邮箱详情 --%>
<c:if test="${not empty email}">
    <div class="modal fade" id="mailNoticeModal" tabindex="-1" aria-labelledby="mailNoticeLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="mailNoticeLabel">支付成功</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="关闭"></button>
                </div>
                <div class="modal-body">
                    <p class="mb-2">
                        购买成功邮件已存入站内邮箱（收件邮箱：
                        <strong><c:out value="${email.toEmail}"/></strong>），请确认。
                    </p>
                    <p class="text-muted small mb-0">
                        点击“查看邮件”可以打开站内邮箱查看邮件内容。
                    </p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">稍后查看</button>
                    <a class="btn btn-primary" href="${ctx}/mail/detail?id=${email.id}">查看邮件</a>
                </div>
            </div>
        </div>
    </div>
    <script>
        // 页面加载后自动弹出邮件提示
        document.addEventListener('DOMContentLoaded', function () {
            new bootstrap.Modal(document.getElementById('mailNoticeModal')).show();
        });
    </script>
</c:if>
</body>
</html>
