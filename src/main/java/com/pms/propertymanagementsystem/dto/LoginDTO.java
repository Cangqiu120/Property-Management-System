package com.pms.propertymanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 第二步登录：选择角色后进行完整登录
 */
@Data
public class LoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "角色不能为空")
    private String role;
}
