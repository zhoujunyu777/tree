package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理员登录响应。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员登录响应")
public class AdminLoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "访问令牌", example = "c706a60b-45f8-4ebd-8d9b-5276f9d89a4f")
    private String token;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "有效期，单位：秒", example = "7200")
    private Long expiresIn;

    @Schema(description = "管理员信息")
    private AdminUserVO admin;

    @Schema(description = "用户信息，兼容部分前端命名")
    private AdminUserVO user;
}
