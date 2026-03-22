package com.pms.propertymanagementsystem.controller;

import com.pms.propertymanagementsystem.common.PageResult;
import com.pms.propertymanagementsystem.common.Result;
import com.pms.propertymanagementsystem.dto.UserDTO;
import com.pms.propertymanagementsystem.security.JwtAuthenticationFilter;
import com.pms.propertymanagementsystem.service.UserService;
import com.pms.propertymanagementsystem.vo.UserVO;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<PageResult<UserVO>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone) {

        return Result.success(userService.getUserPage(current, size, username, phone));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody UserDTO userDTO) {
        userService.addUser(userDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(userDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
