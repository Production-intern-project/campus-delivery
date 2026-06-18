package com.campus.delivery.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@Builder
public class LoginResponse {

    /** JWT token */
    private String token;

    /** token 类型 */
    @Builder.Default
    private String tokenType = "Bearer";

    /** 用户 ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 角色 */
    private String role;

    /** 头像 */
    private String avatarUrl;

    /** 宿舍 */
    private String dormitory;
}
