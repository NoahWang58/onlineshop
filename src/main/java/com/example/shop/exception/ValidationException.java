package com.example.shop.exception;

/**
 * 业务校验失败（用户输入不合法、用户名重复等）。
 *
 * <p>由 Service 抛出，Servlet 捕获后把 message 显示在页面上。
 * 这类异常属于“用户能看懂的错误”，不应该变成 500 页面。</p>
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
