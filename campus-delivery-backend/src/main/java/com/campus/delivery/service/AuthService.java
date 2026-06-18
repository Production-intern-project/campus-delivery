package com.campus.delivery.service;

import com.campus.delivery.dto.request.LoginRequest;
import com.campus.delivery.dto.request.RegisterRequest;
import com.campus.delivery.dto.response.LoginResponse;
import com.campus.delivery.entity.User;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 根据ID获取用户信息
     */
    User getUserById(Long userId);
}
