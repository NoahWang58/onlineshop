<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>支付 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <h1 class="h4 mb-3">订单支付</h1>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>

    <div class="card shadow-sm">
        <div class="card-body">
            <p class="mb-1">订单号：<strong><c:out value="${order.orderNo}"/></strong></p>
            <p class="mb-1">下单时间：${order.createdAtText}</p>
            <p class="mb-1">
                状态：<span class="badge bg-warning text-dark">${order.statusLabel}</span>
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

            <form method="post" action="${ctx}/order/pay">
                <input type="hidden" name="orderNo" value="<c:out value='${order.orderNo}'/>">
                <button type="submit" class="btn btn-primary">模拟支付</button>
                <a class="btn btn-outline-secondary" href="${ctx}/products">取消，稍后支付</a>
            </form>
            <p class="text-muted small mt-3 mb-0">
                本实验使用模拟支付：点击后订单状态变为“已付款”，并发送订单确认邮件。
            </p>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P4 支付
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
