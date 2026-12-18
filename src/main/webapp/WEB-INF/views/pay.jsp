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

            <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#payModal">
                去支付
            </button>
            <a class="btn btn-outline-secondary" href="${ctx}/products">取消，稍后支付</a>
            <p class="text-muted small mt-3 mb-0">
                本实验使用模拟支付：在弹窗中输入 6 位支付密码后，订单状态变为“已付款”，订单确认邮件会保存到站内邮箱。
            </p>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P4 支付
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<%-- 模拟支付弹窗：仿微信支付的支付密码输入 --%>
<div class="modal fade" id="payModal" tabindex="-1" aria-labelledby="payModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content">
            <form id="payForm" method="post" action="${ctx}/order/pay">
                <div class="modal-header">
                    <h5 class="modal-title" id="payModalLabel">模拟支付</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="关闭"></button>
                </div>
                <div class="modal-body text-center">
                    <p class="text-muted mb-1">订单金额</p>
                    <p class="fs-3 fw-bold mb-3">
                        ¥<fmt:formatNumber value="${order.totalAmount}" type="number"
                                           minFractionDigits="2" maxFractionDigits="2"/>
                    </p>
                    <input type="hidden" name="orderNo" value="<c:out value='${order.orderNo}'/>">

                    <label for="payPassword" class="form-label">请输入支付密码</label>
                    <input type="password" class="form-control text-center" id="payPassword"
                           name="payPassword" maxlength="6" inputmode="numeric" autocomplete="off"
                           pattern="\d{6}" required
                           style="letter-spacing: 0.6em; font-size: 1.3rem;">
                    <div class="form-text">演示环境统一支付密码：123456</div>
                    <div id="payHint" class="text-danger small"></div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">取消</button>
                    <button type="submit" class="btn btn-primary">确认支付</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    (function () {
        var form = document.getElementById('payForm');
        var input = document.getElementById('payPassword');
        var hint = document.getElementById('payHint');

        // 只允许输入数字，最多 6 位
        input.addEventListener('input', function () {
            this.value = this.value.replace(/\D/g, '').slice(0, 6);
            hint.textContent = '';
        });

        // 提交前校验：必须正好 6 位数字
        form.addEventListener('submit', function (e) {
            if (!/^\d{6}$/.test(input.value)) {
                e.preventDefault();
                hint.textContent = '请输入 6 位数字支付密码';
                input.focus();
            }
        });

        <%-- 支付失败（如密码错误）返回本页时，自动重新打开弹窗 --%>
        <c:if test="${not empty error}">
        new bootstrap.Modal(document.getElementById('payModal')).show();
        </c:if>
    })();
</script>
</body>
</html>
