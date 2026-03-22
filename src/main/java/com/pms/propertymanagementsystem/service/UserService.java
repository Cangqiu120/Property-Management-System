package com.pms.propertymanagementsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.propertymanagementsystem.dto.LoginDTO;
import com.pms.propertymanagementsystem.dto.RegisterDTO;
import com.pms.propertymanagementsystem.dto.UserDTO;
import com.pms.propertymanagementsystem.dto.UsernamePasswordDTO;
import com.pms.propertymanagementsystem.entity.User;
import com.pms.propertymanagementsystem.vo.LoginVO;
import com.pms.propertymanagementsystem.vo.UserRoleListVO;
import com.pms.propertymanagementsystem.vo.UserVO;
import com.pms.propertymanagementsystem.common.PageResult;

public interface UserService extends IService<User> {
    /**
     * 第一步：验证用户名密码，返回角色列表
     */
    UserRoleListVO getUserRoles(UsernamePasswordDTO dto);

    /**
     * 第二步：选择角色后完整登录，生成Token
     */
    LoginVO login(LoginDTO loginDTO);

    LoginVO register(RegisterDTO registerDTO);
    UserVO getUserInfo(Long userId, String role);
    PageResult<UserVO> getUserPage(Long current, Long size, String username, String phone);
    void addUser(UserDTO userDTO);
    void updateUser(UserDTO userDTO);
    void deleteUser(Long id);

    /**
     * 用户登出，清除Redis中的登录状态
     */
    void logout(String token, Long userId, String role);
}
