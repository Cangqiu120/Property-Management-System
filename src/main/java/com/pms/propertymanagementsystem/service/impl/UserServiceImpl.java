package com.pms.propertymanagementsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pms.propertymanagementsystem.common.PageResult;
import com.pms.propertymanagementsystem.dto.LoginDTO;
import com.pms.propertymanagementsystem.dto.RegisterDTO;
import com.pms.propertymanagementsystem.dto.UserDTO;
import com.pms.propertymanagementsystem.dto.UsernamePasswordDTO;
import com.pms.propertymanagementsystem.entity.User;
import com.pms.propertymanagementsystem.mapper.UserMapper;
import com.pms.propertymanagementsystem.security.UserPrincipal;
import com.pms.propertymanagementsystem.service.UserService;
import com.pms.propertymanagementsystem.utils.JwtUtil;
import com.pms.propertymanagementsystem.vo.LoginVO;
import com.pms.propertymanagementsystem.vo.UserRoleListVO;
import com.pms.propertymanagementsystem.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.security.SecurityUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.pms.propertymanagementsystem.common.Constants.Role.USER;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String USER_TOKEN_PREFIX = "user:token:";
    private static final String USER_INFO_PREFIX = "user:info:";
    private static final long TOKEN_EXPIRE_HOURS = 24;

    @Override
    public UserRoleListVO getUserRoles(UsernamePasswordDTO dto){
        List<User> users = userMapper.selectByUsername(dto.getUsername());

        // 检查用户是否存在
        if (users == null || users.isEmpty()) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码（所有身份密码相同，取第一个验证）
        User firstUser = users.get(0);
        if (!dto.getPassword().equals(firstUser.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        UserRoleListVO userRoleListVO = new UserRoleListVO();
        userRoleListVO.setUsername(firstUser.getUsername());
        List<String> roles = new ArrayList<String>();
        for(int i = 0;i < users.size();i++){
            roles.add(users.get(i).getRole());
        }
        userRoleListVO.setRoles(roles);
        return userRoleListVO;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = userMapper.selectByUsernameAndRole(loginDTO.getUsername(), loginDTO.getRole());

        if (user == null) {
            throw new RuntimeException("用户身份不存在");
        }
        // 明文密码验证（仅用于测试）
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 将token和用户信息存入Redis
        String tokenKey = USER_TOKEN_PREFIX + token;
        String userInfoKey = USER_INFO_PREFIX + user.getId() + ":" + user.getRole();

        redisTemplate.opsForValue().set(tokenKey, user.getId() + ":" + user.getRole(), TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        redisTemplate.opsForValue().set(userInfoKey, convertToVO(user), TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);

        log.info("角色 {} 用户 {} 登录成功，Token已存入Redis", loginDTO.getRole(),loginDTO.getUsername());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserInfo(convertToVO(user));
        return loginVO;
    }

    @Override
    public LoginVO register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsernameAndRole(registerDTO.getUsername(), "OWNER");
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setRole(USER); // 默认普通用户角色
        user.setStatus(1); // 启用状态
        userMapper.insert(user);

        // 注册成功后自动生成 Token，实现自动登录
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserInfo(convertToVO(user));
        return loginVO;
    }

    @Override
    public UserVO getUserInfo(Long userId, String role) {
        // 先从Redis中获取用户信息
        String userInfoKey = USER_INFO_PREFIX + userId + ":" + role;
        UserVO userVO = (UserVO) redisTemplate.opsForValue().get(userInfoKey);

        if (userVO != null) {
            log.info("从Redis获取用户信息成功: userId={}, role={}", userId, role);
            log.info("详情信息：{}", userVO);
            return userVO;
        }

        // Redis中没有，从数据库查询
        User user = userMapper.selectByIdAndRole(userId, role);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        userVO = convertToVO(user);
        // 存入Redis
        redisTemplate.opsForValue().set(userInfoKey, userVO, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        return userVO;
    }


    @Override
    public PageResult<UserVO> getUserPage(Long current, Long size, String username, String phone) {
        PageHelper.startPage(current.intValue(), size.intValue());
        List<UserVO> userVOList = userMapper.selectUserPage(username, phone);

        //log.info("获取用户分页列表成功，当前页: {}, 每页大小: {}, 总数: {}", current, size, userVOList);
        // 先获取分页信息
        PageInfo<UserVO> pageInfo = new PageInfo<>(userVOList);

    
        return PageResult.of(pageInfo.getTotal(), userVOList, current, size);
    }

    @Override
    @Transactional
    public void addUser(UserDTO userDTO) {
        List<User> existUsers = userMapper.selectByUsername(userDTO.getUsername());
        if (existUsers.size() > 0) {
            throw new RuntimeException("用户名已存在");
        }

        String Role = userDTO.getRole();
        log.info("角色字符串: '{}'", Role);
        //将Role跟据，切分
        String[] roles = Role.split(",");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long grantorId = userPrincipal.getUserId();

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPhone(userDTO.getPhone());
        user.setRealName(userDTO.getRealName());
        user.setPassword(userDTO.getPassword());
        user.setEmail(userDTO.getEmail());
        user.setStatus(1);
        userMapper.addUser(user);
        for (String roleCode : roles) {
            roleCode = roleCode.trim();
            if (roleCode.isEmpty()) continue;

            log.info("为用户 {} 分配角色: {}, 有效期: {} - {}",
                    user.getId(), roleCode, userDTO.getValidFrom(), userDTO.getValidTo());

            int roleResult = userMapper.addRoleUser(
                    user.getId(),
                    roleCode,
                    userDTO.getValidFrom(),
                    userDTO.getValidTo(),
                    grantorId
            );

            if (roleResult == 0) {
                String errorMsg = "角色不存在或已停用: " + roleCode;
                log.warn(errorMsg);
                throw new IllegalArgumentException(errorMsg);
            }
        }
    }

    @Override
    @Transactional
    public void updateUser(UserDTO userDTO) {
        User user = new User();
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(userDTO.getPassword());
        }
        String Role = userDTO.getRole();
        log.info("角色字符串: '{}'", Role);
        //将Role跟据，切分
        String[] roles = Role.split(",");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long grantorId = userPrincipal.getUserId();

        user.setId(userDTO.getId());
        user.setUsername(userDTO.getUsername());
        user.setPhone(userDTO.getPhone());
        user.setRealName(userDTO.getRealName());
        user.setPassword(userDTO.getPassword());
        user.setEmail(userDTO.getEmail());
        user.setStatus(1);
        userMapper.updateUser(user);

        //先删除所有该角色的关系

        userMapper.deleteRoleById(userDTO.getId());
        for (String roleCode : roles){
            int roleResult = userMapper.addRoleUser(
                    user.getId(),
                    roleCode,
                    userDTO.getValidFrom(),
                    userDTO.getValidTo(),
                    grantorId
            );

            if (roleResult == 0) {
                String errorMsg = "角色不存在或已停用: " + roleCode;
                log.warn(errorMsg);
                throw new IllegalArgumentException(errorMsg);
            }
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        removeById(id);
        userMapper.deleteRoleById(id);
    }

    @Override
    public void logout(String token, Long userId, String role) {
        // 清除Redis中的token和用户信息
        String tokenKey = USER_TOKEN_PREFIX + token;
        String userInfoKey = USER_INFO_PREFIX + userId + ":" + role;

        redisTemplate.delete(tokenKey);
        redisTemplate.delete(userInfoKey);

        log.info("用户登出成功: userId={}, role={}", userId, role);
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
