<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>商品列表 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">

    <%-- 搜索栏
         autocomplete="off"：关闭浏览器对该输入框的表单历史。
         浏览器历史是本地数据，之前用错误编码提交过的关键词会以乱码形式留在下拉框里，
         而且服务端每次都会回填 value，浏览器不会刷新旧记录，所以干脆关掉。 --%>
    <form class="row g-2 mb-4" method="get" action="${pageContext.request.contextPath}/products"
          autocomplete="off">
        <div class="col-12 col-md-6">
            <input type="text" class="form-control" name="keyword" autocomplete="off" spellcheck="false"
                   value="${fn:escapeXml(keyword)}" placeholder="输入商品名称，例如：耳机">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-primary">搜索</button>
        </div>
        <c:if test="${not empty keyword}">
            <div class="col-auto">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/products">清除</a>
            </div>
        </c:if>
    </form>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">
            <c:choose>
                <c:when test="${not empty keyword}">搜索“<c:out value="${keyword}"/>”</c:when>
                <c:otherwise>全部商品</c:otherwise>
            </c:choose>
        </h1>
        <span class="text-muted">共 <strong>${result.total}</strong> 件商品</span>
    </div>

    <c:choose>
        <c:when test="${empty result.list}">
            <div class="alert alert-info">
                没有找到符合条件的商品。
                <a href="${pageContext.request.contextPath}/products" class="alert-link">查看全部商品</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-3">
                <c:forEach var="p" items="${result.list}">
                    <div class="col-6 col-md-3">
                        <div class="card h-100 shadow-sm">
                            <div class="card-img-top bg-body-secondary d-flex align-items-center justify-content-center"
                                 style="height: 110px;">
                                <span class="display-6 text-secondary">${fn:substring(p.name, 0, 1)}</span>
                            </div>
                            <div class="card-body d-flex flex-column">
                                <h2 class="h6 card-title text-truncate" title="<c:out value='${p.name}'/>">
                                    <c:out value="${p.name}"/>
                                </h2>
                                <p class="text-danger fw-bold mb-2">
                                    ¥<fmt:formatNumber value="${p.price}" type="number"
                                                       minFractionDigits="2" maxFractionDigits="2"/>
                                </p>
                                <div class="mt-auto d-flex justify-content-between align-items-center">
                                    <c:choose>
                                        <c:when test="${p.stock > 0}">
                                            <span class="badge bg-success">有货</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">缺货</span>
                                        </c:otherwise>
                                    </c:choose>
                                    <c:url var="detailUrl" value="/product">
                                        <c:param name="id" value="${p.id}"/>
                                    </c:url>
                                    <a class="btn btn-sm btn-outline-primary" href="${detailUrl}">查看详情</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <%@ include file="fragments/pagination.jspf" %>
        </c:otherwise>
    </c:choose>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P1 商品列表与搜索
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
