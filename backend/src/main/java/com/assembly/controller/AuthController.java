package com.assembly.controller;

import com.assembly.dto.LoginDTO;
import com.assembly.dto.Result;
import com.assembly.entity.User;
import com.assembly.service.UserService;
import com.assembly.utils.JwtUtil;
import com.assembly.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "用户登录、登出等接口")
public class AuthController {
    
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            LoginVO loginVO = userService.login(loginDTO);
            return Result.success("登录成功", loginVO);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result<String> logout() {
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            log.info("用户登出: {}", currentUser.getUsername());
        } else {
            log.info("用户登出: anonymous");
        }
        return Result.success("登出成功");
    }
    
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<LoginVO> getUserInfo() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(jwtUtil.getTokenFromRequest());
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRoles(Arrays.asList("ADMIN", "PRODUCTION_MANAGER"));
        loginVO.setPermissions(Arrays.asList("order:create", "order:approve", "task:manage"));
        return Result.success(loginVO);
    }
    
    @GetMapping("/test/encode-password")
    @Operation(summary = "测试密码加密（仅用于开发）")
    public Result<String> encodePassword(@RequestParam String password) {
        String encoded = userService.encodePassword(password);
        return Result.success("加密后的密码", encoded);
    }
}
