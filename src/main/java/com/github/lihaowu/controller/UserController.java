package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserDao userDao;

    @GetMapping("/info")
    public ResponseResult<String> info() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String name = authentication != null ? authentication.getName() : "anonymous";
        return ResponseResult.success(name);
    }

    @GetMapping("/list")
    public ResponseResult<List<User>> list() {
        return ResponseResult.success(userDao.selectList(null));
    }

    @GetMapping("/byUsername")
    public ResponseResult<User> byUsername(@RequestParam String username) {
        return ResponseResult.success(userDao.selectByUsername(username));
    }

    @GetMapping("/vip")
    @PreAuthorize("hasAuthority('vip')")
    public ResponseResult<String> vip() {
        return ResponseResult.success("vip 专属接口");
    }
}
