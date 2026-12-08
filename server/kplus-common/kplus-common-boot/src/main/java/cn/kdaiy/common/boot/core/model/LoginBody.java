package cn.kdaiy.common.boot.core.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 用户登录对象
 */
@Data
@EqualsAndHashCode(of="username")
public class LoginBody
{
    /**
     * 用户名
     */
    @NotNull(message = "用户名不能为空！")
    private String username;

    /**
     * 用户密码（AES加密）
     */
    @NotNull(message = "用户密码不能为空！")
    private String password;

    /**
     * 记住我
     */
    private Boolean rememberMe;

    /**
     * 验证码
     */
    private String code;

    /**
     * 唯一标识
     */
    private String uuid;

}
