package com.it.luobotou.controller;

import com.it.luobotou.common.Result;
import com.it.luobotou.dto.response.UserInfoResponse;
import com.it.luobotou.entity.User;
import com.it.luobotou.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return null;
    }

    @GetMapping("/info")
    public Result<UserInfoResponse> getUserInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        UserInfoResponse userInfo = userService.getUserInfo(userId);
        return Result.success(userInfo);
    }

    @PutMapping("/info")
    public Result<?> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        user.setId(userId);
        userService.update(user);
        return Result.success("更新成功");
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword, HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        User user = userService.findById(userId);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        userService.updatePassword(userId, user.getUsername(), passwordEncoder.encode(newPassword));
        return Result.success("密码修改成功");
    }

    @DeleteMapping("/delete")
    public Result<?> deleteUser(HttpServletRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        
        userService.deleteUser(userId);
        return Result.success("账户注销成功");
    }
}
