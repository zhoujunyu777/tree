package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.dto.AdminLoginDTO;
import com.ancienttree.platform.service.AdminAuthService;
import com.ancienttree.platform.vo.AdminLoginVO;
import com.ancienttree.platform.vo.AdminUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员认证接口。
 */
@RestController
@RequestMapping("/admin/auth")
@Tag(name = "管理员认证", description = "数据库管理员登录、登录状态确认与退出接口")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "使用数据库管理员账号登录，成功后返回动态 token。")
    public Result<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO loginDTO,
                                      HttpServletRequest request) {
        return Result.success(adminAuthService.login(loginDTO, request));
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前管理员信息", description = "前端携带 Authorization: Bearer token 请求，用于判断管理员登录状态。")
    public Result<AdminUserVO> me(
            @Parameter(description = "Authorization 请求头，格式：Bearer {token}", required = true)
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        return Result.success(adminAuthService.me(authorizationHeader));
    }

    @PostMapping("/logout")
    @Operation(summary = "管理员退出登录", description = "移除当前 token，使其立即失效。")
    public Result<Void> logout(
            @Parameter(description = "Authorization 请求头，格式：Bearer {token}", required = true)
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        adminAuthService.logout(authorizationHeader);
        return Result.success();
    }
}
