package com.assembly.service;

import com.assembly.dto.LoginDTO;
import com.assembly.entity.User;
import com.assembly.vo.LoginVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);
    
    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);
    
    /**
     * 获取当前登录用户
     */
    User getCurrentUser();
    
    /**
     * 修改密码
     */
    boolean updatePassword(String userId, String oldPassword, String newPassword);
    
    /**
     * 加密密码（测试用）
     */
    String encodePassword(String rawPassword);
}
