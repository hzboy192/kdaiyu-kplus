package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.Anonymous;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.ChangePasswdBody;
import cn.kdaiy.common.boot.core.service.SysUserService;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import org.apache.http.util.Asserts;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 用户信息维护
 * 区别sysUserController,当前类是登录用户对自身信息查询修改等操作
 *
 * @author hzboy192
 * @since v1
 */
@RestController
@RequestMapping("/user")
public class MyProfileController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 保存当前用户信息表
     *
     * @param sysUser 用户信息表
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PutMapping
    public Response<Boolean> save(@RequestBody SysUserEntity sysUser) {
        sysUser.setUserId(SecurityUtils.getUserId());
        return Response.success(sysUserService.saveOrUpdate(sysUser));
    }

    /**
     * 获取当前用户信息
     * <p>
     * 区别于current服务，当前服务只提供登录用户基本信息，无权限、角色信息。
     * </p>
     * @return 用户信息表详情
     */
    @GetMapping
    public Response<SysUserEntity> getInfo() {
        Long userId = SecurityUtils.getUserId();
        return Response.success(sysUserService.getById(userId));
    }


    /**
     * 修改我的密码
     * <p>
     * 当前登录用户修改自己的密码，密码修改成功后，根据需要调用logout注销，强制重新登录。
     * </p>
     * @param entity 修改密码实体
     * @return Response
     */
    @PutMapping("modifyMyPasswd")
    public Response<?> changePassword(@RequestBody ChangePasswdBody entity) {
        entity.setUserId(SecurityUtils.getUserId());
        try {
            boolean result = sysUserService.changePassword(entity);
            if (!result) {
                return Response.bizError("修改密码失败!");
            }
        } catch (BizException e) {
            return Response.bizError(e.getMessage());
        }
        return Response.success();
    }

    /**
     * 重置密码(匿名方法)
     * <p>
     * 用户忘记密码时，调用此接口重置密码。需要提供身份认证信息，如手机号、邮箱、等并提供验证码进行验证。<br>
     * 密码前端验证通过后必须AES加密后提交。
     * </p>
     */
    @PutMapping("resetMyPasswd")
    @Anonymous
    public Response<?> resetPasswd(@RequestBody @Valid ChangePasswdBody entity) {
        Asserts.check(StringUtils.isNotEmpty(entity.getUserName()), "用户账号不能为空!");
        // 前端密码使用AES加密传输，重置前先解密
        try {
            entity.setNewPassword(AESUtils.decrypt(entity.getNewPassword()));
        } catch (RuntimeException e) {
            return Response.bizError("密码格式错误！");
        }
        try {
            String key = sysUserService.validateCaptcha(entity.getUserName(), entity.getUuid(), entity.getCode());
            boolean result = sysUserService.resetUserPwd(entity.getUserName(), entity.getNewPassword());
            if (!result) {
                return Response.bizError("重置密码失败!");
            }
            sysUserService.removeCaptcha(key);
        } catch (BizException e) {
            return Response.bizError(e.getMessage());
        }
        return Response.success(null, "密码已重置，请重新登录！");
    }
}