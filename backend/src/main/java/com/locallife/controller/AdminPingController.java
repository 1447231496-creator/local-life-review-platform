package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.security.LoginUser;
import com.locallife.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminPingController {

    @GetMapping("/ping")
    public Result<String> ping() {
        LoginUser user = UserContext.require();
        return Result.ok("管理员权限验证通过：" + user.username());
    }
}
