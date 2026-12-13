package com.example.shop.exception;

/**
 * 业务校验失败（用户输入不合法、用户名重复、库存不足等）。
 *
 * <p>由 Service 抛出，Servlet 捕获后把 message 显示在页面上。
 * 这类异常属于“用户能看懂的错误”，不应该变成 500 页面。</p>
 */
public class ValidationException extends Exception {

    /**
     * 用可直接展示给用户的错误消息构造异常。
     *
     * @param message 错误提示，例如“库存不足，最多可购买 20 件”
     */
    public ValidationException(String message) {
        super(message);
    }
}
