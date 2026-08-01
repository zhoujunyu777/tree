package com.ancienttree.platform.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用 HTTP 语义向业务层映射的响应码（非教学业务专用）。
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),

    PARAM_ERROR(400, "参数错误"),

    FILE_UPLOAD_ERROR(400, "文件上传失败"),

    UNAUTHORIZED(401, "未授权"),

    FORBIDDEN(403, "禁止访问"),

    NOT_FOUND(404, "资源不存在"),

    INTERNAL_SERVER_ERROR(500, "服务器内部错误");

    private final Integer code;

    private final String msg;
}
