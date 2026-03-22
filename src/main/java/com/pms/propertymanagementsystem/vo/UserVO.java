package com.pms.propertymanagementsystem.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private String avatarUrl;

    private String role;
    private String roles;
    private Integer status;
    private LocalDateTime createTime;
}
