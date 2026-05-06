package com.reservation.service;

import com.reservation.dto.RegisterRequest;
import com.reservation.entity.User;
import com.reservation.exception.BusinessException;
import com.reservation.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务类
 */
@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 用户注册
     */
    public User register(RegisterRequest request) {
        logger.info("用户注册: {}", request.getUsername());
        
        // 检查用户名是否已存在
        if (userMapper.countByUsername(request.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        
        userMapper.insert(user);
        logger.info("用户注册成功: {}", user.getUsername());
        
        return user;
    }
    
    /**
     * 根据用户名查询用户
     */
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    /**
     * 根据ID查询用户
     */
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    /**
     * 分页查询用户
     */
    public Map<String, Object> findByPage(String keyword, String role, int page, int size) {
        int offset = (page - 1) * size;
        List<User> list = userMapper.findByPage(keyword, role, offset, size);
        int total = userMapper.count(keyword, role);
        
        // 清除密码
        list.forEach(u -> u.setPassword(null));
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    /**
     * 创建用户
     */
    public User create(User user) {
        logger.info("创建用户: {}", user.getUsername());
        
        if (userMapper.countByUsername(user.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }
    
    /**
     * 更新用户
     */
    public User update(Long id, User user) {
        logger.info("更新用户: {}", id);
        
        User existing = userMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setId(id);
        // 如果密码不为空，则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        userMapper.update(user);
        return userMapper.findById(id);
    }
    
    /**
     * 更新用户状态
     */
    public void updateStatus(Long id, Integer status) {
        logger.info("更新用户状态: id={}, status={}", id, status);
        
        User existing = userMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        
        userMapper.updateStatus(id, status);
    }
    
    /**
     * 删除用户
     */
    public void delete(Long id) {
        logger.info("删除用户: {}", id);
        
        User existing = userMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        
        userMapper.deleteById(id);
    }
    
    /**
     * 统计用户数量
     */
    public int countAll() {
        return userMapper.count(null, null);
    }
}
