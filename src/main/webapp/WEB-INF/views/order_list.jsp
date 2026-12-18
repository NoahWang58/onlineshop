<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>我的订单 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <h1 class="h4 mb-3">我的订单</h1>

    <c:if test="${not empty sessionScope.orderFlash}">
        <div class="alert alert-${sessionScope.orderFlashType} alert-dismissible fade show" role="alert">
            <c:out value="${sessionScope.orderFlash}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="关闭"></button>
        </div>
        <c:remove var="orderFlash" scope="session"/>
        <c:remove var="orderFlashType" scope="session"/>
    </c:if>

    <%-- 状态筛选 --%>
    <ul class="nav nav-pills mb-3 flex-wrap gap-1">
        <li class="nav-item">
            <a class="nav-link ${empty status ? 'active' : ''}" href="${ctx}/orders">全部</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${status == 'PENDING' ? 'active' : ''}" href="${ctx}/orders?status=PENDING">待付款</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${status == 'PAID' ? 'active' : ''}" href="${ctx}/orders?status=PAID">已付款</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${status == 'SHIPPED' ? 'active' : ''}" href="${ctx}/orders?status=SHIPPED">已发货</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${status == 'COMPLETED' ? 'active' : ''}" href="${ctx}/orders?status=COMPLETED">已完成</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${status == 'CANCELLED' ? 'active' : ''}" href="${ctx}/orders?status=CANCELLED">已取消</a>
        </li>
    </ul>

    <c:choose>
        <c:when test="${empty result.list}">
            <div class="alert alert-info">
                还没有符合条件的订单，去<a href="${ctx}/products" class="alert-link">挑选商品</a>吧。
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table align-middle bg-white shadow-sm">
                    <thead class="table-light">
                    <tr>
                        <th>订单号</th>
                        <th style="width: 160px;">下单时间</th>
                        <th class="text-end" style="width: 140px;">金额</th>
                        <th class="text-center" style="width: 110px;">状态</th>
                        <th class="text-center" style="width: 100px;">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${result.list}">
                        <tr>
                            <td><c:out value="${order.orderNo}"/></td>
                            <td class="text-muted small">${order.createdAtText}</td>
                            <td class="text-end">
                                ¥<fmt:formatNumber value="${order.totalAmount}" type="number"
                                                   minFractionDigits="2" maxFractionDigits="2"/>
                            </td>
                            <td class="text-center">
                                <span class="badge
                                    ${order.status == 'PAID' ? 'bg-primary' : ''}
                                    ${order.status == 'PENDING' ? 'bg-warning text-dark' : ''}
                                    ${order.status == 'SHIPPED' ? 'bg-info text-dark' : ''}
                                    ${order.status == 'COMPLETED' ? 'bg-success' : ''}
                                    ${order.status == 'CANCELLED' ? 'bg-secondary' : ''}">
                                    ${order.statusLabel}
                                </span>
                            </td>
                            <td class="text-center">
                                <a class="btn btn-sm btn-outline-primary"
                                   href="${ctx}/order/detail?id=${order.id}">详情</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <%@ include file="fragments/order_pagination.jspf" %>
        </c:otherwise>
    </c:choose>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · 我的订单
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
