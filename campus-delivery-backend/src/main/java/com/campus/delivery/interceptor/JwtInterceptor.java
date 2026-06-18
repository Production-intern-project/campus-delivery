package com.campus.delivery.interceptor;

import com.campus.delivery.common.JwtUtil;
import com.campus.delivery.common.ResultCode;
import com.campus.delivery.common.UserContext;
import com.campus.delivery.exception.BusinessException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * JWT 鉴权拦截器
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    /** 放行的路径前缀 */
    private static final Set<String> WHITE_LIST = Set.of(
            "/api/auth/login",
            "/api/auth/register",
            "/doc.html",
            "/swagger-ui",
            "/v3/api-docs",
            "/webjars",
            "/favicon.ico",
            "/ws",
            "/campus-data",
            "/api/campus"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        String uri = request.getRequestURI();
        // 白名单放行
        if (WHITE_LIST.stream().anyMatch(uri::startsWith)) {
            return true;
        }
        // OPTIONS 预检放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        String token = auth.substring(7);
        if (!jwtUtil.verify(token)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 解析用户信息，存入 request 与 ThreadLocal
        Claims claims = jwtUtil.parse(token);
        Long userId = Long.valueOf(claims.get("userId").toString());
        String username = claims.getSubject();
        String role = claims.get("role").toString();
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);
        UserContext.set(new UserContext.CurrentUser(userId, username, role));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 防止 ThreadLocal 内存泄漏
        UserContext.clear();
    }
}
