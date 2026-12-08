<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h1 class="h4 mb-3">登录</h1>

                    <c:if test="${param.registered == '1'}">
                        <div class="alert alert-success py-2">注册成功，请登录。</div>
                    </c:if>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2"><c:out value="${error}"/></div>
                    </c:if>

                    <form method="post" action="${ctx}/login">
                        <%-- 登录后回跳的地址，由 AuthFilter 生成，只允许站内路径 --%>
                        <input type="hidden" name="redirect" value="${fn:escapeXml(param.redirect)}">

                        <div class="mb-3">
                            <label class="form-label" for="username">用户名</label>
                            <input type="text" class="form-control" id="username" name="username"
                                   value="${fn:escapeXml(username)}" autocomplete="username" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="password">密码</label>
                            <input type="password" class="form-control" id="password" name="password"
                                   autocomplete="current-password" required>
                        </div>

                        <button type="submit" class="btn btn-primary w-100">登录</button>
                    </form>

                    <p class="text-center text-muted small mt-3 mb-0">
                        还没有账号？<a href="${ctx}/register">立即注册</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P2 用户登录
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
