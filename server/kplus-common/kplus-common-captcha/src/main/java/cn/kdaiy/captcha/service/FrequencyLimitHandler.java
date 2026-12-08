package cn.kdaiy.captcha.service;

import cn.kdaiy.captcha.constant.Constants;
import cn.kdaiy.captcha.enums.RepCodeEnum;
import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;

import java.util.Objects;
import java.util.Properties;

/**
 * @author: nnd
 * @date: 2024/10/9 10:37:02
 * @version: v1.0
 */
public interface FrequencyLimitHandler {

    String LIMIT_KEY = CacheConstants.CAPTCHA_CODE_KEY + "req:limit-%s-%s";

    String LIMIT_KEY_LOCK = "lock";

    String LIMIT_KEY_FAIL = "fail";

    String LIMIT_KEY_GET = "get";

    String LIMIT_KEY_CHECK = "check";

    String LIMIT_KEY_VERIFY = "verify";

    /**
     * get 接口限流
     *
     * @param captchaVO
     * @return
     */
    Response<?> validateGet(CaptchaVO captchaVO);

    /**
     * check接口限流
     *
     * @param captchaVO
     * @return
     */
    Response<?> validateCheck(CaptchaVO captchaVO);

    /**
     * verify接口限流
     *
     * @param captchaVO
     * @return
     */
    Response<?> validateVerify(CaptchaVO captchaVO);


    /***
     * 验证码接口限流:
     *      客户端ClientUid 组件实例化时设置一次，如：场景码+UUID，客户端可以本地缓存,保证一个组件只有一个值
     *
     * 针对同一个客户端的请求，做如下限制:
     * get
     * 	 1分钟内check失败5次，锁定5分钟
     * 	 1分钟内不能超过120次。
     * check:
     *   1分钟内不超过600次
     * verify:
     *   1分钟内不超过600次
     */
    class DefaultLimitHandler implements FrequencyLimitHandler {
        private Properties config;
        private CacheService cacheService;

        public DefaultLimitHandler(Properties config, CacheService cacheService) {
            this.config = config;
            this.cacheService = cacheService;
        }

        private String getClientCId(CaptchaVO input, String type) {
            return String.format(LIMIT_KEY ,type, input.getClientUid());
        }

        @Override
        public Response<?> validateGet(CaptchaVO d) {
            // 无客户端身份标识，不限制
            if(StringUtils.isEmpty(d.getClientUid())){
                return null;
            }
            String getKey = getClientCId(d, FrequencyLimitHandler.LIMIT_KEY_GET);
            String lockKey = getClientCId(d, FrequencyLimitHandler.LIMIT_KEY_LOCK);
            // 失败次数过多，锁定
            if (Objects.nonNull(cacheService.get(lockKey))) {
                return Response.bizError(RepCodeEnum.API_REQ_LOCK_GET_ERROR, RepCodeEnum.API_REQ_LOCK_GET_ERROR.getDesc());
            }
            boolean getCountsKeyExists = cacheService.exists(getKey);
            Long getCounts = cacheService.increment(getKey, 1L);
            if (!getCountsKeyExists) {
                cacheService.setExpire(getKey, 60L);
            }
            // 1分钟内请求次数过多
            if (getCounts > Long.parseLong(config.getProperty(Constants.REQ_GET_MINUTE_LIMIT, "120"))) {
                return Response.bizError(RepCodeEnum.API_REQ_LIMIT_GET_ERROR, RepCodeEnum.API_REQ_LIMIT_GET_ERROR.getDesc());
            }

            // 失败次数验证
            String failKey = getClientCId(d, FrequencyLimitHandler.LIMIT_KEY_FAIL);
            String failCnts = cacheService.get(failKey);
            // 没有验证失败，通过校验
            if (Objects.isNull(failCnts)) {
                return null;
            }
            // 1分钟内失败5次
            if (Long.parseLong(failCnts) > Long.parseLong(config.getProperty(Constants.REQ_GET_LOCK_LIMIT, "5"))) {
                // get接口锁定5分钟
                cacheService.set(lockKey, "1", Long.parseLong(config.getProperty(Constants.REQ_GET_LOCK_SECONDS, "300")));
                return Response.bizError(RepCodeEnum.API_REQ_LOCK_GET_ERROR, RepCodeEnum.API_REQ_LOCK_GET_ERROR.getDesc());
            }
            return null;
        }

        @Override
        public Response<?> validateCheck(CaptchaVO d) {
            // 无客户端身份标识，不限制
            if(StringUtils.isEmpty(d.getClientUid())){
                return null;
            }
            /*String getKey = getClientCId(d, "GET");
            if(Objects.isNull(cacheService.get(getKey))){
                return ResponseModel.errorMsg(RepCodeEnum.API_REQ_INVALID);
            }*/
            String key = getClientCId(d, FrequencyLimitHandler.LIMIT_KEY_CHECK);

            boolean getCountsKeyExists = cacheService.exists(key);
            Long getCounts = cacheService.increment(key, 1L);
            if (!getCountsKeyExists) {
                cacheService.setExpire(key, 60L);
            }

            if (getCounts > Long.parseLong(config.getProperty(Constants.REQ_CHECK_MINUTE_LIMIT, "600"))) {
                return Response.bizError(RepCodeEnum.API_REQ_LIMIT_CHECK_ERROR, RepCodeEnum.API_REQ_LIMIT_CHECK_ERROR.getDesc());
            }
            return null;
        }

        @Override
        public Response<?> validateVerify(CaptchaVO d) {
            String key = getClientCId(d, FrequencyLimitHandler.LIMIT_KEY_VERIFY);
            boolean getCountsKeyExists = cacheService.exists(key);
            Long getCounts = cacheService.increment(key, 1L);
            if (!getCountsKeyExists) {
                cacheService.setExpire(key, 60L);
            }
            if (getCounts > Long.parseLong(config.getProperty(Constants.REQ_VALIDATE_MINUTE_LIMIT, "600"))) {
                return Response.bizError(RepCodeEnum.API_REQ_LIMIT_VERIFY_ERROR, RepCodeEnum.API_REQ_LIMIT_VERIFY_ERROR.getDesc());
            }
            return null;
        }
    }

}
