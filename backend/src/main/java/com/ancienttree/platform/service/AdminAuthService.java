package com.ancienttree.platform.service;

import com.ancienttree.platform.dto.AdminLoginDTO;
import com.ancienttree.platform.security.LoginUser;
import com.ancienttree.platform.vo.AdminLoginVO;
import com.ancienttree.platform.vo.AdminUserVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 管理员认证服务。
 */
public interface AdminAuthService {

    AdminLoginVO login(AdminLoginDTO loginDTO, HttpServletRequest request);

    AdminUserVO me(String authorizationHeader);

    void logout(String authorizationHeader);

    LoginUser getLoginUser(String authorizationHeader);

    boolean isValidToken(String authorizationHeader);
}
