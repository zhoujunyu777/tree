package com.ancienttree.platform.security;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 后台登录用户的 Token 会话快照。
 */
@Data
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private String username;

    private String realName;

    private Long roleId;

    private String roleCode;

    private String roleName;

    private String lastLoginIp;

    private LocalDateTime lastLoginTime;

    private LocalDateTime expireAt;
}
