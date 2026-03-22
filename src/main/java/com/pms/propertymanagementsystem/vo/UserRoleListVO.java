package com.pms.propertymanagementsystem.vo;

import lombok.Data;

import java.util.List;

/**
 * 第一步登录返回：用户角色列表
 */
@Data
public class UserRoleListVO {
    private String username;
    private List<String> roles;

}
