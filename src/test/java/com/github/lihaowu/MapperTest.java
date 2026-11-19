package com.github.lihaowu;

import com.github.lihaowu.dao.UserDao;
import com.github.lihaowu.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class MapperTest {

    @Autowired
    UserDao userDao;

    @Test
    public void testUserDao() {
        List<User> users = userDao.selectList(null);
        System.out.println(users);
    }
}
