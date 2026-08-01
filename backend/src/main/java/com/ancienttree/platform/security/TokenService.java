package com.ancienttree.platform.security;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 管理后台内存 Token 服务。
 */
@Service
public class TokenService {

    public static final long EXPIRES_IN_SECONDS = 7200L;
    private static final String TOKEN_PREFIX = "Bearer ";

    private final ConcurrentMap<String, LoginUser> tokenStore = new ConcurrentHashMap<>();

    public String createToken(LoginUser loginUser) {
        String token = UUID.randomUUID().toString();
        loginUser.setExpireAt(LocalDateTime.now().plusSeconds(EXPIRES_IN_SECONDS));
        tokenStore.put(token, loginUser);
        return token;
    }

    public LoginUser getLoginUser(String token) {
        String rawToken = resolveToken(token);
        if (!StringUtils.hasText(rawToken)) {
            return null;
        }

        LoginUser loginUser = tokenStore.get(rawToken);
        if (loginUser == null) {
            return null;
        }
        if (loginUser.getExpireAt() == null || loginUser.getExpireAt().isBefore(LocalDateTime.now())) {
            tokenStore.remove(rawToken);
            return null;
        }
        return loginUser;
    }

    public void removeToken(String token) {
        String rawToken = resolveToken(token);
        if (StringUtils.hasText(rawToken)) {
            tokenStore.remove(rawToken);
        }
    }

    public String resolveToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader)) {
            return null;
        }
        String token = authorizationHeader.trim();
        if (token.startsWith(TOKEN_PREFIX)) {
            token = token.substring(TOKEN_PREFIX.length()).trim();
        }
        return StringUtils.hasText(token) ? token : null;
    }
}
