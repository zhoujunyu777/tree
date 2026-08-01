package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 当前管理员信息。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "当前管理员信息")
public class AdminUserVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "真实姓名", example = "系统管理员")
    private String realName;

    @Schema(description = "显示名称，兼容旧前端", example = "系统管理员")
    private String nickname;

    @Schema(description = "角色标识，兼容旧前端", example = "admin")
    private String role;

    @Schema(description = "角色编码", example = "ADMIN")
    private String roleCode;

    @Schema(description = "角色名称", example = "系统管理员")
    private String roleName;

    @Schema(description = "上一次登录IP")
    private String lastLoginIp;

    @Schema(description = "上一次登录时间")
    private LocalDateTime lastLoginTime;
}
