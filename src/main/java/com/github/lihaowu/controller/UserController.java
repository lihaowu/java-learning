package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.model.User;
import com.github.lihaowu.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "用户", description = "用户信息查询")
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "当前登录用户", description = "返回 SecurityContext 中的用户名")
    @GetMapping("/info")
    public ResponseResult<String> info() {
        return ResponseResult.success(userService.currentUsername());
    }

    @Operation(summary = "用户列表")
    @GetMapping("/list")
    public ResponseResult<List<User>> list() {
        return ResponseResult.success(userService.list());
    }

    @Operation(summary = "按用户名查询")
    @GetMapping("/byUsername")
    public ResponseResult<User> byUsername(@RequestParam String username) {
        return ResponseResult.success(userService.getByUsername(username));
    }

    @Operation(summary = "管理员专属接口", description = "需要 ROLE_ADMIN，用于演示方法级鉴权")
    @GetMapping("/vip")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<String> vip() {
        return ResponseResult.success("管理员专属接口");
    }
}
