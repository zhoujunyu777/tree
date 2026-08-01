package com.ancienttree.platform.config;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.security.LoginUser;
import com.ancienttree.platform.service.AdminAuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 管理端 Token 校验过滤器。
 */
@Component
public class AdminTokenFilter extends OncePerRequestFilter {

    public static final String LOGIN_USER_ATTRIBUTE = "LOGIN_USER";

    private final AdminAuthService adminAuthService;
    private final ObjectMapper objectMapper;

    public AdminTokenFilter(AdminAuthService adminAuthService, ObjectMapper objectMapper) {
        this.adminAuthService = adminAuthService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = getApplicationPath(request);
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || !path.startsWith("/admin/")
                || ("POST".equalsIgnoreCase(request.getMethod()) && "/admin/auth/login".equals(path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        LoginUser loginUser = adminAuthService.getLoginUser(authorization);
        if (loginUser != null) {
            request.setAttribute(LOGIN_USER_ATTRIBUTE, loginUser);
            filterChain.doFilter(request, response);
            return;
        }

        writeUnauthorized(response);
    }

    private String getApplicationPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(),
                Result.error(ResultCode.UNAUTHORIZED.getCode(), "管理员未登录或登录已过期"));
    }
}
