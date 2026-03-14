package com.assembly.service.impl;

import com.assembly.dto.LoginDTO;
import com.assembly.entity.User;
import com.assembly.mapper.UserMapper;
import com.assembly.service.UserService;
import com.assembly.utils.JwtUtil;
import com.assembly.vo.LoginVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
// import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // @Autowired
    // private RedisTemplate<String, Object> redisTemplate;
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        User user = baseMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername());
        
        // 缓存用户信息 (Redis暂时禁用)
        // redisTemplate.opsForValue().set("user:" + user.getUserId(), user, 24, TimeUnit.HOURS);
        
        // 构建返回对象
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRoles(Arrays.asList("ADMIN", "PRODUCTION_MANAGER"));
        loginVO.setPermissions(Arrays.asList("order:create", "order:approve", "task:manage"));
        
        log.info("用户登录成功: {}", user.getUsername());
        return loginVO;
    }
    
    @Override
    public User getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }
    
    @Override
    public User getCurrentUser() {
        String userId = jwtUtil.getCurrentUserId();
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        
        // 先从缓存获取 (Redis暂时禁用)
        // User user = (User) redisTemplate.opsForValue().get("user:" + userId);
        // if (user != null) {
        //     return user;
        // }
        
        // 从数据库获取
        return getById(userId);
    }
    
    @Override
    public boolean updatePassword(String userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }
    
    @Override
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
