package com.assembly.vo;

import lombok.Data;

import java.util.List;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {
    
    private String token;
    
    private String userId;
    
    private String username;
    
    private String realName;
    
    private String avatar;
    
    private List<String> roles;
    
    private List<String> permissions;
}
