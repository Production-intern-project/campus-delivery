package com.campus.delivery.controller;

import com.campus.delivery.common.JwtUtil;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.LoginRequest;
import com.campus.delivery.dto.request.RegisterRequest;
import com.campus.delivery.dto.response.LoginResponse;
import com.campus.delivery.entity.User;
import com.campus.delivery.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "登录注册相关接口")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        // 从请求头提取token并直接解析userId（不依赖拦截器属性）
        String auth = request.getHeader("Authorization");
        String token = auth.substring(7);
        Long userId = jwtUtil.getUserId(token);
        return Result.success(authService.getUserById(userId));
    }
}
