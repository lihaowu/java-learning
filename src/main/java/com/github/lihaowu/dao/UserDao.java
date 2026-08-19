package com.github.lihaowu.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.lihaowu.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDao extends BaseMapper<User> {

    User selectByUsername(@Param("username") String username);
}
