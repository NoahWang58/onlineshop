<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>购物车 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">

    <%-- 操作结果提示：显示一次后从 session 移除 --%>
    <c:if test="${not empty sessionScope.cartFlash}">
        <div class="alert alert-${sessionScope.cartFlashType} alert-dismissible fade show" role="alert">
            <c:out value="${sessionScope.cartFlash}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="关闭"></button>
        </div>
        <c:remove var="cartFlash" scope="session"/>
        <c:remove var="cartFlashType" scope="session"/>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">我的购物车</h1>
        <a class="btn btn-outline-secondary btn-sm" href="${ctx}/products">继续购物</a>
    </div>

    <c:choose>
        <c:when test="${empty items}">
            <div class="alert alert-info">
                购物车还是空的，去<a href="${ctx}/products" class="alert-link">挑点商品</a>吧。
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table align-middle bg-white shadow-sm">
                    <thead class="table-light">
                    <tr>
                        <th>商品</th>
                        <th class="text-end" style="width: 130px;">单价</th>
                        <th class="text-center" style="width: 190px;">数量</th>
                        <th class="text-end" style="width: 130px;">小计</th>
                        <th class="text-center" style="width: 100px;">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="item" items="${items}">
                        <tr>
                            <td>
                                <a href="${ctx}/product?id=${item.productId}" class="text-decoration-none">
                                    <c:out value="${item.productName}"/>
                                </a>
                                <div class="text-muted small">库存 ${item.stock}</div>
                            </td>
                            <td class="text-end">
                                ¥<fmt:formatNumber value="${item.price}" type="number"
                                                   minFractionDigits="2" maxFractionDigits="2"/>
                            </td>
                            <td>
                                <form class="d-flex justify-content-center gap-1" method="post"
                                      action="${ctx}/cart/update">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <input type="number" class="form-control form-control-sm text-center"
                                           name="quantity" value="${item.quantity}" min="0"
                                           max="${item.stock}" style="width: 80px;">
                                    <button class="btn btn-sm btn-outline-secondary" type="submit">更新</button>
                                </form>
                            </td>
                            <td class="text-end">
                                ¥<fmt:formatNumber value="${item.subtotal}" type="number"
                                                   minFractionDigits="2" maxFractionDigits="2"/>
                            </td>
                            <td class="text-center">
                                <form method="post" action="${ctx}/cart/remove">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <button class="btn btn-sm btn-outline-danger" type="submit">删除</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr class="table-light">
                        <td colspan="3" class="text-end fw-bold">合计</td>
                        <td class="text-end fw-bold text-danger">
                            ¥<fmt:formatNumber value="${cartTotal}" type="number"
                                               minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td></td>
                    </tr>
                    </tfoot>
                </table>
            </div>

            <div class="d-flex justify-content-end align-items-center gap-3 mt-3">
                <span class="text-muted small">结算功能将在 P4 阶段开放</span>
                <button class="btn btn-primary" type="button" disabled>去结算</button>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P3 购物车
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
