package com.locallife.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.locallife.common.Result;
import com.locallife.dto.UserStatusRequest;
import com.locallife.dto.UserVO;
import com.locallife.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<IPage<UserVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        return Result.ok(userService.getAdminPage(page, size, keyword, role, status));
    }

    @PutMapping("/{id}/status")
    public Result<UserVO> updateStatus(@PathVariable("id") Long id,
                                       @Valid @RequestBody UserStatusRequest request) {
        return Result.ok(userService.updateStatus(id, request));
    }
}
