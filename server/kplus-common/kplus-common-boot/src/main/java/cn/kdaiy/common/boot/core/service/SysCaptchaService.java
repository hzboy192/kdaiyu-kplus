package cn.kdaiy.common.boot.core.service;

import cn.kdaiy.common.basic.vo.Response;

import java.io.Serializable;

/**
 * 系统验证码接口
 *
 * @author: peng_hao
 * @date: 2025/1/17 09:44:37
 * @version: v1.0
 */
public interface SysCaptchaService {

    /**
     * 核对验证码(前端), 非必须
     * @param captcha 验证码
     * @return Response：有效 false：无效
     */
    Response<?> check(Serializable captcha);
    
    /**
     * 检验验证码有效性
     *
     * @param code 验证码
     * @return Response：有效 false：无效
     */
    Response<?> verification(String code, String clientUid);

    /**
     * 获取验证码
     * @param captcha 验证码实体
     * @return 验证码
     */
    Response<?> getCaptcha(Serializable captcha);
    
}
