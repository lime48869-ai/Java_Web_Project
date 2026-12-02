package com.ctts.common.interceptor;

import com.ctts.common.context.CurrentUserContext;
import com.ctts.common.context.LoginUser;
import com.ctts.common.jwt.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录认证拦截器：校验 JWT 并将用户信息存入 ThreadLocal
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LoginInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头获取 Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. 校验是否存在且为 Bearer 格式
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            writeError(response, HttpStatus.UNAUTHORIZED, "未登录或缺少认证令牌", request.getRequestURI());
            return false;
        }

        // 3. 提取并校验 Token
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            writeError(response, HttpStatus.UNAUTHORIZED, "认证令牌无效或已过期", request.getRequestURI());
            return false;
        }

        // 4. 解析用户信息并存入 ThreadLocal
        Claims claims = jwtUtil.parseToken(token);
        Object id = claims.get(JwtUtil.CLAIM_USER_ID);
        Long userId = id instanceof Number ? ((Number) id).longValue() : Long.valueOf(id.toString());
        String username = claims.get(JwtUtil.CLAIM_USERNAME, String.class);
        String role = claims.get(JwtUtil.CLAIM_ROLE, String.class);
        CurrentUserContext.set(new LoginUser(userId, username, role));

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 防止线程复用导致用户信息串号
        CurrentUserContext.remove();
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message, String path) throws Exception {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Map<String, Object> body = new HashMap<>();
        body.put("code", status.value());
        body.put("message", message);
        body.put("path", path);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
