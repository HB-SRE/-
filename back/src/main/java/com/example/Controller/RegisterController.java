package com.example.Controller;

import com.example.Result;
import com.example.pojo.User;
import com.example.service.UserService;
import com.example.utils.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class RegisterController {

    @Autowired
    private UserService userService;

    // 手机号正则表达式
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        try {
            // 1. 输入验证
            String validationError = validateUserInput(user);
            if (validationError != null) {
                return Result.badRequest(validationError);
            }

            // 2. 检查用户名是否已存在
            if (userService.isUsernameExists(user.getUsername())) {
                return Result.badRequest("用户名已存在");
            }

            // 3. 设置默认值
            user.setRole("USER");
            user.setCreatedat(new Timestamp(System.currentTimeMillis()));

            // 4. 创建用户
            userService.createUser(user);

            return Result.success("注册成功！");
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("用户注册失败: " + e.getMessage());
            return Result.error("注册失败，请稍后重试");
        }
    }

    /**
     * 验证用户输入
     */
    private String validateUserInput(User user) {
        if (user == null) {
            return "用户信息不能为空";
        }

        // 验证用户名
        if (!StringUtils.hasText(user.getUsername())) {
            return "用户名不能为空";
        }
        if (user.getUsername().length() < 3 || user.getUsername().length() > 20) {
            return "用户名长度必须在3-20个字符之间";
        }

        // 验证密码
        if (!StringUtils.hasText(user.getPassword())) {
            return "密码不能为空";
        }
        
        // 使用密码强度检查
        String passwordStrength = PasswordUtils.checkPasswordStrength(user.getPassword());
        if ("密码长度不能少于6位".equals(passwordStrength)) {
            return passwordStrength;
        }
        
        // 可以根据需要添加密码强度要求
        // if ("弱".equals(passwordStrength)) {
        //     return "密码强度太弱，建议包含大小写字母、数字和特殊字符";
        // }

        // 验证手机号
        if (StringUtils.hasText(user.getPhone())) {
            if (!PHONE_PATTERN.matcher(user.getPhone()).matches()) {
                return "请输入正确的手机号";
            }
        }

        return null; // 验证通过
    }
}
