package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.RepeatSubmit;
import cn.kdaiy.common.boot.core.model.RegisterBody;
import cn.kdaiy.common.boot.core.service.SysConfigService;
import cn.kdaiy.common.boot.core.service.SysRegisterService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 注册服务
 * 
 */
@RestController
public class SysRegisterController
{
    @Resource
    private SysRegisterService registerService;

    @Resource
    private SysConfigService configService;

    /**
     * 用户注册
     * <p>
     * 注意：<br/>
     * 1. username 用户名传手机号或邮箱，用户名和密码主要用来登录使用，用户的中文名称用nickName，主要用来显示。
     * 2. defaultRole 未提供由后端获取参数配置中的 sys.user.registerRole
     * 3. inviteCode 邀请码，更具需要提供。邀请码验证需要借助AOP实现
     * 4. code 验证码验证，发送手机号或邮箱后用户填写验证码提供给后端校验
     * </p>
     * @param user 注册信息
     * @return Response
     */
    @PostMapping("/register")
    @RepeatSubmit
    public Response<?> register(@RequestBody @Valid RegisterBody user)
    {
        if (!configService.selectRegisterEnabled())
        {
            return Response.bizError("当前系统没有开启注册功能！");
        }
        try {
            registerService.register(user);
        } catch (BizException e) {
            return Response.bizError(e.getMessage());
        }
        return Response.success("success");
    }
}
