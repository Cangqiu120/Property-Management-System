package com.pms.propertymanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.propertymanagementsystem.entity.User;
import com.pms.propertymanagementsystem.vo.UserVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询所有身份（一个用户可能有多个角色）
     */
    List<User> selectByUsername(String username);

    /**
     * 根据用户名和角色查询具体身份
     */
    User selectByUsernameAndRole(@Param("username") String username, @Param("role") String role);

    /**
     * 根据用户ID和角色查询具体身份
     */
    User selectByIdAndRole(@Param("userId") Long userId, @Param("role") String role);

    List<UserVO> selectUserPage(String username, String phone);

    @Delete("delete from user_role where user_id = #{userId}")
    boolean deleteRoleById(Long userId);

    int addUser(User user);

    int addRoleUser(@Param("userId") Long userId,
                    @Param("role") String role,
                    @Param("validFrom") LocalDateTime validFrom,
                    @Param("validTo") LocalDateTime validTo,
                    @Param("grantorId") Long grantorId);

    int updateUser(User user);


}
