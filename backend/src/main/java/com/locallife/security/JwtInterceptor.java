package com.locallife.security;

import com.locallife.common.BusinessException;
import com.locallife.entity.User;
import com.locallife.mapper.UserMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;
    private final UserMapper userMapper;

    public JwtInterceptor(JwtService jwtService, UserMapper userMapper) {
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            throw new BusinessException(401, "请先登录");
        }

        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            throw new BusinessException(401, "请先登录");
        }

        LoginUser loginUser;
        try {
            loginUser = jwtService.parseToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }

        User user = userMapper.selectById(loginUser.id());
        if (user == null) {
            throw new BusinessException(401, "用户不存在或已被删除");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());

        String path = request.getRequestURI();
        if ((path.equals("/api/admin") || path.startsWith("/api/admin/"))
                && !"ADMIN".equals(loginUser.role())) {
            throw new BusinessException(403, "无管理员权限");
        }
        if ((path.equals("/api/merchant") || path.startsWith("/api/merchant/"))
                && !"ADMIN".equals(loginUser.role())
                && !"MERCHANT".equals(loginUser.role())) {
            throw new BusinessException(403, "无商家权限");
        }

        UserContext.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
