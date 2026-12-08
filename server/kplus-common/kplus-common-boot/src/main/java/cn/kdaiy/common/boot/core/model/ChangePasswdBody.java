package cn.kdaiy.common.boot.core.model;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 修改用户密码
 *
 * @author: nnd
 * @date: 2024/11/1 14:19:42
 * @version: v1.0
 */
@Data
public class ChangePasswdBody {
    private String uuid;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 账号、邮箱，手机号
     */
    @NotEmpty(message = "账号不能为空！")
    private String userName;
    /**
     * 旧密码
     * 用于存储用户输入的当前密码，以便进行身份验证
     */
    private String oldPassword;
    
    /**
     * 新密码
     * 用于存储用户希望设置的新密码，以完成密码更新
     */
    @NotEmpty(message = "新密码不能为空！")
    private String newPassword;
    
    /**
     * 确认密码
     * 用于存储用户再次输入的新密码，以确认新密码的正确性
     */
    @NotEmpty(message = "确认密码不能为空！")
    private String confirmPassword;

    /**
     * 验证码
     */
    @NotEmpty(message = "验证码不能为空！")
    private String code;
}
