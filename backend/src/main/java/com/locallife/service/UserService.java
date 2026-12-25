package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.locallife.common.BusinessException;
import com.locallife.dto.UserStatusRequest;
import com.locallife.dto.UserVO;
import com.locallife.entity.User;
import com.locallife.mapper.UserMapper;
import com.locallife.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public IPage<UserVO> getAdminPage(int page, int size,
                                      String keyword,
                                      String role,
                                      Integer status) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Page<User> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String k = keyword.trim();
            wrapper.and(w -> w.like(User::getUsername, k)
                    .or()
                    .like(User::getNickname, k));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role.trim());
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt)
                .orderByDesc(User::getId);

        Page<User> userPage = userMapper.selectPage(pageParam, wrapper);
        Page<UserVO> result = new Page<>(
                userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        result.setRecords(userPage.getRecords().stream()
                .map(UserVO::from)
                .toList());
        return result;
    }

    public UserVO updateStatus(Long id, UserStatusRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (id.equals(UserContext.require().id()) && request.getStatus() == 0) {
            throw new BusinessException(400, "不能禁用自己的账号");
        }

        user.setStatus(request.getStatus());
        userMapper.updateById(user);
        return UserVO.from(user);
    }
}
