<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow-sm">
                <div class="card-body p-4">
                    <h1 class="h4 mb-3">注册</h1>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2"><c:out value="${error}"/></div>
                    </c:if>

                    <form method="post" action="${ctx}/register">
                        <div class="mb-3">
                            <label class="form-label" for="username">用户名</label>
                            <input type="text" class="form-control" id="username" name="username"
                                   value="${fn:escapeXml(username)}" autocomplete="username"
                                   minlength="3" maxlength="20" required>
                            <div class="form-text">3-20 位字母、数字或下划线</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="email">邮箱</label>
                            <input type="email" class="form-control" id="email" name="email"
                                   value="${fn:escapeXml(email)}" autocomplete="email" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="password">密码</label>
                            <input type="password" class="form-control" id="password" name="password"
                                   autocomplete="new-password" minlength="6" maxlength="32" required>
                            <div class="form-text">6-32 位</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="confirmPassword">确认密码</label>
                            <input type="password" class="form-control" id="confirmPassword"
                                   name="confirmPassword" autocomplete="new-password" required>
                        </div>

                        <button type="submit" class="btn btn-primary w-100">注册</button>
                    </form>

                    <p class="text-center text-muted small mt-3 mb-0">
                        已有账号？<a href="${ctx}/login">去登录</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P2 用户注册
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
