package com.pms.propertymanagementsystem.controller;

import com.pms.propertymanagementsystem.common.Result;
import com.pms.propertymanagementsystem.dto.LoginDTO;
import com.pms.propertymanagementsystem.dto.RegisterDTO;
import com.pms.propertymanagementsystem.dto.UsernamePasswordDTO;
import com.pms.propertymanagementsystem.service.UserService;
import com.pms.propertymanagementsystem.vo.LoginVO;
import com.pms.propertymanagementsystem.vo.UserRoleListVO;
import com.pms.propertymanagementsystem.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static com.pms.propertymanagementsystem.common.Constants.*;
import static com.pms.propertymanagementsystem.common.Constants.TOKEN_PREFIX;

@RestController
@Slf4j
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 第一步登录：验证用户名密码，返回角色列表
     */
    @PostMapping("/login/step1")
    public Result<UserRoleListVO> loginStep1(@Valid @RequestBody UsernamePasswordDTO dto) {
        return Result.success(userService.getUserRoles(dto));
    }

    /**
     * 第二步登录：选择角色后完整登录，生成Token
     */
    @PostMapping("/login/step2")
    public Result<LoginVO> loginStep2(@Valid @RequestBody LoginDTO loginDTO) {
        // 打印完整的请求数据
        System.out.println("========== 收到登录请求 step2 ==========");
        System.out.println("请求时间: " + new java.util.Date());
        System.out.println("用户名: " + loginDTO.getUsername());
        System.out.println("密码: " + loginDTO.getPassword());  // 注意：生产环境不要打印密码
        System.out.println("角色: " + loginDTO.getRole());
        System.out.println("完整请求对象: " + loginDTO);
        System.out.println("======================================");

        // 使用 Slf4j 日志（如果有 @Slf4j 注解）
        log.info("登录请求 step2 - 用户名: {}, 角色: {}", loginDTO.getUsername(), loginDTO.getRole());
        log.debug("登录请求完整数据: {}", loginDTO);

        return Result.success(userService.login(loginDTO));
    }


    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO registerDTO) {

        //1.验证两次密码是否正确，防止跨过前端
        if (!registerDTO.getPassword().equals(registerDTO.getPasswordConfirm())) {
            return Result.error("两次密码不一致");
        }
        return Result.success(userService.register(registerDTO));
    }

    @GetMapping("/info")
    public Result<UserVO> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(USER_ID);
        String role = (String) request.getAttribute(ROLE);
        log.info("info----获取用户信息 - 用户ID: {}, 角色: {}", userId, role);
        return Result.success(userService.getUserInfo(userId, role));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(USER_ID);
        String role = (String) request.getAttribute(ROLE);
        String token = request.getHeader(TOKEN_HEADER);
        if (token != null && token.startsWith(TOKEN_PREFIX)) {
            token = token.substring(TOKEN_PREFIX.length());
        }

        if (userId != null && role != null && token != null) {
            userService.logout(token, userId, role);
        }
        return Result.success();
    }
}
