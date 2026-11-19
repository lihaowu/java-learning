package com.github.lihaowu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 上下文冒烟测试：验证 Spring 容器能正常启动、应用入口 Bean 存在。
 * 测试专用配置见 src/test/resources/application-test.yml（关闭 Kafka 监听器自动启动）。
 */
@SpringBootTest
@ActiveProfiles("test")
class JavaLearningApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
        assertThat(context.getBean(JavaLearningApplication.class)).isNotNull();
    }
}
