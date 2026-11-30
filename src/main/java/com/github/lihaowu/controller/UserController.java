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

    /** 默认权限校验（hasAuthority） */
    @Operation(summary = "当前登录用户", description = "默认权限校验：@PreAuthorize(\"hasAuthority('user:info')\")")
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('user:info')")
    public ResponseResult<String> info() {
        return ResponseResult.success(userService.currentUsername());
    }

    /** 默认权限校验（hasAuthority） */
    @Operation(summary = "用户列表", description = "默认权限校验：@PreAuthorize(\"hasAuthority('user:list')\")")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('user:list')")
    public ResponseResult<List<User>> list() {
        return ResponseResult.success(userService.list());
    }

    /** 自定义权限校验（@ss.hasPermi）+ 默认角色校验（hasRole） */
    @Operation(summary = "按用户名查询",
            description = "自定义权限校验：@PreAuthorize(\"@ss.hasPermi('user:query') and (hasRole('ADMIN') or #username == authentication.name)\")")
    @GetMapping("/byUsername")
    @PreAuthorize("@ss.hasPermi('user:query') and (hasRole('ADMIN') or #username == authentication.name)")
    public ResponseResult<User> byUsername(@RequestParam String username) {
        return ResponseResult.success(userService.getByUsername(username));
    }

    /** 自定义权限校验（@ss.hasPermi） */
    @Operation(summary = "管理员专属接口", description = "自定义权限校验：@PreAuthorize(\"@ss.hasPermi('user:vip')\")")
    @GetMapping("/vip")
    @PreAuthorize("@ss.hasPermi('user:vip')")
    public ResponseResult<String> vip() {
        return ResponseResult.success("管理员专属接口");
    }
}
