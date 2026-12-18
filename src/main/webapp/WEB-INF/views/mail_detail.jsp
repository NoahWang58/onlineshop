<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${email.subject}"/> - 我的邮箱</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <a class="btn btn-outline-secondary btn-sm mb-3" href="${ctx}/mail">返回收件箱</a>

    <div class="card shadow-sm">
        <div class="card-body">
            <h1 class="h5"><c:out value="${email.subject}"/></h1>
            <div class="text-muted small mb-3">
                发件人：在线商城系统 &nbsp;|&nbsp;
                收件人：<c:out value="${email.toEmail}"/> &nbsp;|&nbsp;
                时间：${email.createdAtText}
            </div>

            <div class="alert alert-secondary py-2">
                本邮件为站内模拟邮件，保存在站内邮箱中，未真实发送到外部邮箱。
            </div>

            <hr>
            <div style="white-space: pre-wrap;"><c:out value="${email.content}"/></div>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · 我的邮箱
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
