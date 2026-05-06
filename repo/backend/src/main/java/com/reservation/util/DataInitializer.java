package com.reservation.util;

import com.reservation.entity.User;
import com.reservation.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 确保admin用户密码正确
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("开始检查并初始化数据...");
        
        // 检查admin用户密码
        User admin = userMapper.findByUsername("admin");
        if (admin != null) {
            // 验证密码是否正确
            if (!passwordEncoder.matches("123456", admin.getPassword())) {
                logger.info("修复admin用户密码...");
                admin.setPassword(passwordEncoder.encode("123456"));
                userMapper.update(admin);
                logger.info("admin用户密码已修复");
            } else {
                logger.info("admin用户密码正确");
            }
        }
        
        // 检查user1用户密码
        User user1 = userMapper.findByUsername("user1");
        if (user1 != null && !passwordEncoder.matches("123456", user1.getPassword())) {
            logger.info("修复user1用户密码...");
            user1.setPassword(passwordEncoder.encode("123456"));
            userMapper.update(user1);
        }
        
        // 检查user2用户密码
        User user2 = userMapper.findByUsername("user2");
        if (user2 != null && !passwordEncoder.matches("123456", user2.getPassword())) {
            logger.info("修复user2用户密码...");
            user2.setPassword(passwordEncoder.encode("123456"));
            userMapper.update(user2);
        }
        
        logger.info("数据初始化完成");
    }
}
