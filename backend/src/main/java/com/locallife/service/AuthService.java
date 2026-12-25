package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.dto.AuthResponse;
import com.locallife.dto.LoginRequest;
import com.locallife.dto.RegisterRequest;
import com.locallife.dto.UserVO;
import com.locallife.entity.User;
import com.locallife.mapper.UserMapper;
import com.locallife.security.JwtService;
import com.locallife.security.LoginUser;
import com.locallife.security.UserContext;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserVO register(RegisterRequest request) {
        String username = request.getUsername().trim();
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (count != null && count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        String nickname = request.getNickname();
        user.setNickname(nickname == null || nickname.isBlank() ? username : nickname.trim());
        user.setRole("USER");
        user.setStatus(1);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(400, "用户名已存在");
        }

        User saved = userMapper.selectById(user.getId());
        return UserVO.from(saved);
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.getUsername().trim();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserVO.from(user));
    }

    public UserVO currentUser() {
        LoginUser loginUser = UserContext.require();
        User user = userMapper.selectById(loginUser.id());
        if (user == null) {
            throw new BusinessException(401, "用户不存在或已被删除");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        return UserVO.from(user);
    }
}
