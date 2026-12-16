<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>结算 - 在线购物网站</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="fragments/header.jspf" %>

<main class="container py-4">
    <h1 class="h4 mb-3">确认订单</h1>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>

    <div class="row g-4">
        <div class="col-md-7">
            <div class="card shadow-sm">
                <div class="card-header bg-white fw-bold">商品清单</div>
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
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
                        <tfoot>
                        <tr class="table-light">
                            <td colspan="3" class="text-end fw-bold">合计</td>
                            <td class="text-end fw-bold text-danger">
                                ¥<fmt:formatNumber value="${cartTotal}" type="number"
                                                   minFractionDigits="2" maxFractionDigits="2"/>
                            </td>
                        </tr>
                        </tfoot>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-md-5">
            <div class="card shadow-sm">
                <div class="card-header bg-white fw-bold">收货信息</div>
                <div class="card-body">
                    <form method="post" action="${ctx}/order/create">
                        <div class="mb-3">
                            <label class="form-label" for="receiverName">收货人</label>
                            <input type="text" class="form-control" id="receiverName" name="receiverName"
                                   value="${fn:escapeXml(receiverName)}" maxlength="50" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="receiverPhone">联系电话</label>
                            <input type="text" class="form-control" id="receiverPhone" name="receiverPhone"
                                   value="${fn:escapeXml(receiverPhone)}" maxlength="20" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="receiverAddress">收货地址</label>
                            <textarea class="form-control" id="receiverAddress" name="receiverAddress"
                                      rows="2" maxlength="255" required>${fn:escapeXml(receiverAddress)}</textarea>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="remark">备注（选填）</label>
                            <input type="text" class="form-control" id="remark" name="remark"
                                   value="${fn:escapeXml(remark)}" maxlength="255">
                        </div>

                        <button type="submit" class="btn btn-primary w-100">提交订单</button>
                    </form>
                    <p class="text-muted small mt-3 mb-0">
                        提交后进入支付页；支付成功后系统会发送订单确认邮件。
                    </p>
                </div>
            </div>
            <a class="btn btn-outline-secondary mt-3" href="${ctx}/cart">返回购物车</a>
        </div>
    </div>
</main>

<footer class="container py-4 text-center text-muted small">
    在线购物网站 · P4 结算
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
