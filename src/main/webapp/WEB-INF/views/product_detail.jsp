<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${product.name}"/> - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">

    <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
            <li class="breadcrumb-item">
                <a href="${pageContext.request.contextPath}/products">商品列表</a>
            </li>
            <li class="breadcrumb-item active" aria-current="page">商品详情</li>
        </ol>
    </nav>

    <div class="card shadow-sm">
        <div class="row g-0">
            <div class="col-md-4 bg-body-secondary d-flex align-items-center justify-content-center"
                 style="min-height: 260px;">
                <span class="display-1 text-secondary">${fn:substring(product.name, 0, 1)}</span>
            </div>
            <div class="col-md-8">
                <div class="card-body">
                    <h1 class="h3"><c:out value="${product.name}"/></h1>
                    <p class="text-muted mb-2">商品编号：${product.id}</p>

                    <p class="fs-3 text-danger fw-bold mb-3">
                        ¥<fmt:formatNumber value="${product.price}" type="number"
                                           minFractionDigits="2" maxFractionDigits="2"/>
                    </p>

                    <p class="mb-1">
                        库存：
                        <c:choose>
                            <c:when test="${product.stock > 0}">
                                <span class="badge bg-success">${product.stock} 件</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-secondary">暂时缺货</span>
                            </c:otherwise>
                        </c:choose>
                    </p>

                    <hr>

                    <div class="d-flex gap-2 align-items-center">
                        <c:choose>
                            <c:when test="${product.stock > 0}">
                                <form class="d-flex gap-2 align-items-center" method="post"
                                      action="${pageContext.request.contextPath}/cart/add">
                                    <input type="hidden" name="productId" value="${product.id}">
                                    <label class="visually-hidden" for="quantity">数量</label>
                                    <input type="number" class="form-control" id="quantity" name="quantity"
                                           value="1" min="1" max="${product.stock}" style="width: 90px;">
                                    <button type="submit" class="btn btn-primary">加入购物车</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <button type="button" class="btn btn-secondary" disabled>暂时缺货</button>
                            </c:otherwise>
                        </c:choose>
                        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/products">继续浏览</a>
                    </div>

                    <p class="text-muted small mt-3 mb-0">
                        商品详情页在 P1 阶段只展示基础字段，后续会补充图片、描述和分类。
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P1 商品详情
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
