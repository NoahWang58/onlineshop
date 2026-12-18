<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>我的邮箱 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">我的邮箱</h1>
        <span class="text-muted small">
            收件邮箱：<c:out value="${sessionScope.user.email}"/>
        </span>
    </div>

    <div class="alert alert-info py-2">
        这是站内模拟邮箱，系统生成的订单确认邮件会保存在这里，用于模拟真实收件箱。
    </div>

    <c:choose>
        <c:when test="${empty emails}">
            <div class="alert alert-secondary">还没有收到任何邮件。</div>
        </c:when>
        <c:otherwise>
            <div class="card shadow-sm">
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th style="width: 46%;">主题</th>
                            <th>收件人</th>
                            <th style="width: 150px;">时间</th>
                            <th style="width: 130px;">状态</th>
                            <th style="width: 100px;"></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="mail" items="${emails}">
                            <tr>
                                <td><c:out value="${mail.subject}"/></td>
                                <td><c:out value="${mail.toEmail}"/></td>
                                <td class="text-muted small">${mail.createdAtText}</td>
                                <td>
                                    <span class="badge bg-success">${mail.statusLabel}</span>
                                </td>
                                <td class="text-end">
                                    <a class="btn btn-sm btn-outline-primary"
                                       href="${ctx}/mail/detail?id=${mail.id}">查看</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · 我的邮箱
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
