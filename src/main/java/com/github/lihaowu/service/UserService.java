package com.github.lihaowu.service;

import com.github.lihaowu.model.User;

import java.util.List;

/**
 * 用户业务：查询与当前登录人信息。
 */
public interface UserService {

    List<User> list();

    User getByUsername(String username);

    String currentUsername();
}
