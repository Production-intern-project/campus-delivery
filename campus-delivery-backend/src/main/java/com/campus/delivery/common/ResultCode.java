package com.campus.delivery.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或token失效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),

    // 业务错误 1xxx
    PARAM_ERROR(1001, "参数校验失败"),
    USER_NOT_EXIST(1002, "用户不存在"),
    USER_PASSWORD_ERROR(1003, "用户名或密码错误"),
    USER_ACCOUNT_DISABLED(1004, "账号已禁用"),
    USER_EXIST(1005, "用户已存在"),

    ORDER_NOT_EXIST(1101, "订单不存在"),
    ORDER_STATUS_ERROR(1102, "订单状态异常"),
    ORDER_CANNOT_CANCEL(1103, "订单不可取消"),

    DISH_NOT_EXIST(1201, "菜品不存在"),
    DISH_STOCK_ERROR(1202, "菜品库存不足"),

    RESOURCE_NOT_AVAILABLE(1301, "无可用配送资源"),
    DISPATCH_FAILED(1302, "调度失败"),

    SYSTEM_ERROR(5000, "系统异常");

    private final Integer code;
    private final String message;
}
