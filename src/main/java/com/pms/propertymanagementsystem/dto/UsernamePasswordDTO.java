package com.pms.propertymanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 第一步登录：仅验证用户名和密码，返回角色列表
 */
@Data
public class UsernamePasswordDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
