<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>订单详情 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <a class="btn btn-outline-secondary btn-sm mb-3" href="${ctx}/orders">返回我的订单</a>

    <c:if test="${not empty sessionScope.orderFlash}">
        <div class="alert alert-${sessionScope.orderFlashType} alert-dismissible fade show" role="alert">
            <c:out value="${sessionScope.orderFlash}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="关闭"></button>
        </div>
        <c:remove var="orderFlash" scope="session"/>
        <c:remove var="orderFlashType" scope="session"/>
    </c:if>

    <div class="card shadow-sm mb-3">
        <div class="card-body">
            <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                <div>
                    <h1 class="h5 mb-1">订单 <c:out value="${order.orderNo}"/></h1>
                    <p class="text-muted small mb-0">
                        下单时间：${order.createdAtText}
                        <c:if test="${not empty order.paidAtText}"> ｜ 支付时间：${order.paidAtText}</c:if>
                        <c:if test="${not empty order.shippedAtText}"> ｜ 发货时间：${order.shippedAtText}</c:if>
                        <c:if test="${not empty order.completedAtText}"> ｜ 完成时间：${order.completedAtText}</c:if>
                    </p>
                </div>
                <span class="badge fs-6
                    ${order.status == 'PAID' ? 'bg-primary' : ''}
                    ${order.status == 'PENDING' ? 'bg-warning text-dark' : ''}
                    ${order.status == 'SHIPPED' ? 'bg-info text-dark' : ''}
                    ${order.status == 'COMPLETED' ? 'bg-success' : ''}
                    ${order.status == 'CANCELLED' ? 'bg-secondary' : ''}">
                    ${order.statusLabel}
                </span>
            </div>

            <hr>

            <div class="row small">
                <div class="col-md-6">
                    <p class="mb-1"><span class="text-muted">收货人：</span><c:out value="${order.receiverName}"/></p>
                    <p class="mb-1"><span class="text-muted">联系电话：</span><c:out value="${order.receiverPhone}"/></p>
                    <p class="mb-1"><span class="text-muted">收货地址：</span><c:out value="${order.receiverAddress}"/></p>
                    <c:if test="${not empty order.remark}">
                        <p class="mb-1"><span class="text-muted">备注：</span><c:out value="${order.remark}"/></p>
                    </c:if>
                </div>
                <div class="col-md-6 text-md-end">
                    <p class="mb-1 text-muted">订单金额</p>
                    <p class="fs-3 fw-bold text-danger mb-1">
                        ¥<fmt:formatNumber value="${order.totalAmount}" type="number"
                                           minFractionDigits="2" maxFractionDigits="2"/>
                    </p>
                    <c:if test="${order.status == 'CANCELLED' and not empty order.cancelReason}">
                        <p class="text-muted mb-0">取消原因：<c:out value="${order.cancelReason}"/></p>
                    </c:if>
                </div>
            </div>

            <c:choose>
                <c:when test="${order.status == 'PENDING'}">
                    <hr>
                    <div class="d-flex gap-2">
                        <a class="btn btn-primary" href="${ctx}/order/pay?orderNo=${order.orderNo}">去支付</a>
                        <form method="post" action="${ctx}/order/cancel"
                              onsubmit="return confirm('确定取消该订单？取消后库存会恢复。');">
                            <input type="hidden" name="orderId" value="${order.id}">
                            <button class="btn btn-outline-danger" type="submit">取消订单</button>
                        </form>
                    </div>
                </c:when>
                <c:when test="${order.status == 'PAID'}">
                    <hr>
                    <p class="text-muted small mb-0">已付款，等待商家发货。</p>
                </c:when>
                <c:when test="${order.status == 'SHIPPED'}">
                    <hr>
                    <form method="post" action="${ctx}/order/confirm"
                          onsubmit="return confirm('确认已经收到商品？');">
                        <input type="hidden" name="orderId" value="${order.id}">
                        <button class="btn btn-success" type="submit">确认收货</button>
                    </form>
                </c:when>
                <c:when test="${order.status == 'COMPLETED'}">
                    <hr>
                    <p class="text-muted small mb-0">订单已完成，感谢您的购买。</p>
                </c:when>
                <c:when test="${order.status == 'CANCELLED'}">
                    <hr>
                    <p class="text-muted small mb-0">订单已取消。</p>
                </c:when>
            </c:choose>
        </div>
    </div>

    <h2 class="h6">商品明细</h2>
    <div class="table-responsive">
        <table class="table align-middle bg-white shadow-sm">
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
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · 我的订单
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
