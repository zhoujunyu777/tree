package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.dto.AdminLoginDTO;
import com.ancienttree.platform.entity.SysRole;
import com.ancienttree.platform.entity.SysUser;
import com.ancienttree.platform.security.LoginUser;
import com.ancienttree.platform.security.TokenService;
import com.ancienttree.platform.service.AdminAuthService;
import com.ancienttree.platform.service.SysRoleService;
import com.ancienttree.platform.service.SysUserService;
import com.ancienttree.platform.vo.AdminLoginVO;
import com.ancienttree.platform.vo.AdminUserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 数据库管理员认证服务实现。
 */
@Service
public class AdminAuthServiceImpl implements AdminAuthService {

    private static final int ENABLED = 1;
    private static final int NOT_DELETED = 0;

    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AdminAuthServiceImpl(SysUserService sysUserService,
                                SysRoleService sysRoleService,
                                PasswordEncoder passwordEncoder,
                                TokenService tokenService) {
        this.sysUserService = sysUserService;
        this.sysRoleService = sysRoleService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    public AdminLoginVO login(AdminLoginDTO loginDTO, HttpServletRequest request) {
        String username = loginDTO.getUsername() == null ? "" : loginDTO.getUsername().trim();
        String password = loginDTO.getPassword() == null ? "" : loginDTO.getPassword().trim();
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        SysUser user = sysUserService.getByUsername(username);
        if (user == null || !Integer.valueOf(NOT_DELETED).equals(user.getDeleted())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!Integer.valueOf(ENABLED).equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        String previousLoginIp = user.getLastLoginIp();
        java.time.LocalDateTime previousLoginTime = user.getLastLoginTime();

        SysRole role = sysRoleService.getByRoleCode("ADMIN");
        if (role == null || !role.getRoleId().equals(user.getRoleId())) {
            role = null;
        }

        LoginUser loginUser = buildLoginUser(user, role);
        loginUser.setLastLoginIp(previousLoginIp);
        loginUser.setLastLoginTime(previousLoginTime);
        String token = tokenService.createToken(loginUser);
        sysUserService.updateLoginInfo(user.getUserId(), getClientIp(request));

        AdminUserVO admin = toAdminUserVO(loginUser);
        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken(token);
        vo.setTokenType("Bearer");
        vo.setExpiresIn(TokenService.EXPIRES_IN_SECONDS);
        vo.setAdmin(admin);
        vo.setUser(admin);
        return vo;
    }

    @Override
    public AdminUserVO me(String authorizationHeader) {
        LoginUser loginUser = getLoginUser(authorizationHeader);
        if (loginUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "管理员未登录或登录已过期");
        }
        return toAdminUserVO(loginUser);
    }

    @Override
    public void logout(String authorizationHeader) {
        tokenService.removeToken(authorizationHeader);
    }

    @Override
    public LoginUser getLoginUser(String authorizationHeader) {
        return tokenService.getLoginUser(authorizationHeader);
    }

    @Override
    public boolean isValidToken(String authorizationHeader) {
        return getLoginUser(authorizationHeader) != null;
    }

    private LoginUser buildLoginUser(SysUser user, SysRole role) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setRoleId(user.getRoleId());
        loginUser.setRoleCode(role == null ? "ADMIN" : role.getRoleCode());
        loginUser.setRoleName(role == null ? "系统管理员" : role.getRoleName());
        return loginUser;
    }

    private AdminUserVO toAdminUserVO(LoginUser loginUser) {
        AdminUserVO vo = new AdminUserVO();
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setRealName(loginUser.getRealName());
        vo.setNickname(StringUtils.hasText(loginUser.getRealName()) ? loginUser.getRealName() : loginUser.getUsername());
        vo.setRole("admin");
        vo.setRoleCode(loginUser.getRoleCode());
        vo.setRoleName(loginUser.getRoleName());
        vo.setLastLoginIp(loginUser.getLastLoginIp());
        vo.setLastLoginTime(loginUser.getLastLoginTime());
        return vo;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = firstIp(request.getHeader("X-Forwarded-For"));
        if (!StringUtils.hasText(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (!StringUtils.hasText(ip)) {
            ip = request.getRemoteAddr();
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }

    private String firstIp(String forwardedFor) {
        if (!StringUtils.hasText(forwardedFor)) {
            return null;
        }
        return forwardedFor.split(",")[0].trim();
    }
}
