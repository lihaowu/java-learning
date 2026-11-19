package com.github.lihaowu.service.impl;

import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.model.User;
import com.github.lihaowu.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户业务实现：MyBatis-Plus 基础查询，不包含事务边界（M3 再补）。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public List<User> list() {
        return userDao.selectList(null);
    }

    @Override
    public User getByUsername(String username) {
        return userDao.selectByUsername(username);
    }

    @Override
    public String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "anonymous";
    }
}
