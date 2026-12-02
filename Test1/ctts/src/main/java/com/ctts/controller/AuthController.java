package com.ctts.controller;

import com.ctts.common.Result;
import com.ctts.common.annotation.RequireRole;
import com.ctts.common.context.CurrentUserContext;
import com.ctts.common.jwt.JwtUtil;
import com.ctts.dto.UserLoginDTO;
import com.ctts.dto.UserRegisterDTO;
import com.ctts.entity.User;
import com.ctts.exception.BusinessException;
import com.ctts.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器：注册、登录、当前用户、登出
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户登录：校验通过后签发 JWT
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody UserLoginDTO dto) {
        // 1. 查询用户
        User user = userService.findByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 2. 校验密码
        if (!userService.checkPassword(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 3. 校验账号状态
        if (user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        // 4. 生成 JWT
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 5. 清除敏感信息并返回
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success(null);
    }

    /**
     * 获取当前登录用户信息（需携带 Token）
     */
    @GetMapping("/me")
    public Result<User> me() {
        String username = CurrentUserContext.getUsername();
        User user = userService.findByUsername(username);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 管理员专属接口，用于演示角色权限控制
     */
    @GetMapping("/admin/dashboard")
    @RequireRole({"ADMIN"})
    public Result<Map<String, Object>> adminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("welcome", "管理员控制台");
        data.put("operator", CurrentUserContext.getUsername());
        return Result.success(data);
    }

    /**
     * 退出登录（无状态 JWT 由客户端丢弃 Token 即可，此处仅作语义占位）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success(null);
    }
}
