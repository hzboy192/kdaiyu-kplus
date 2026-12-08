package cn.kdaiy.captcha.controller;

import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.common.basic.enums.LimitType;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.Anonymous;
import cn.kdaiy.common.boot.annotation.RateLimiter;
import cn.kdaiy.common.boot.annotation.RepeatSubmit;
import cn.kdaiy.common.boot.core.service.SysCaptchaService;
import cn.kdaiy.common.boot.core.service.SysConfigService;
import cn.kdaiy.common.boot.utils.ServletUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 验证码操作处理
 */
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Resource
    private SysCaptchaService captchaService;

    @Resource
    private SysConfigService configService;

    /**
     * 获取Aj验证码
     * @param request HttpServletRequest
     * @return response
     */
    @Anonymous
    @GetMapping
    @RepeatSubmit(interval = 2 * 1000, message = "验证码获取频率过快，请稍后再试！")
    @RateLimiter(bizCode = "captcha", time = 5 * 60, count = 15, limitType = LimitType.IP)
    public Response<?> get(HttpServletRequest request) {
        assert request.getRemoteHost() != null;
        String captchaType = ServletUtils.getParameter("captchaType");
        CaptchaVO data = new CaptchaVO();
        data.setBrowserInfo(getRemoteId(request));
        data.setCaptchaType(captchaType);
        return captchaService.getCaptcha(data);
    }

    /**
     * 校验验证码
     * @param data 验证码信息
     * @param request HttpServletRequest
     * @return response
     */
    @Anonymous
    @PostMapping("/check")
    @RepeatSubmit(interval = 2 * 1000, message = "验证码获取频率过快，请稍后再试！")
    @RateLimiter(bizCode = "captcha", time = 5 * 60, count = 15, limitType = LimitType.IP)
    public Response<?> check(@RequestBody CaptchaVO data, HttpServletRequest request) {
        data.setBrowserInfo(getRemoteId(request));
        return captchaService.check(data);
    }

    public String getRemoteId(HttpServletRequest request) {
        String xfwd = request.getHeader("X-Forwarded-For");
        String ip = getRemoteIpFromXfwd(xfwd);
        String ua = request.getHeader("user-agent");
        if (StringUtils.isNotBlank(ip)) {
            return ip + ua;
        }
        return request.getRemoteAddr() + ua;
    }

    private String getRemoteIpFromXfwd(String xfwd) {
        if (StringUtils.isNotBlank(xfwd)) {
            String[] ipList = xfwd.split(",");
            return StringUtils.trim(ipList[0]);
        }
        return null;
    }

}
