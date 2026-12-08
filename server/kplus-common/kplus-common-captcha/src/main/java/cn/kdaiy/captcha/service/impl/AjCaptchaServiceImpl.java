package cn.kdaiy.captcha.service.impl;

import cn.kdaiy.captcha.config.properties.AjCaptchaProperties;
import cn.kdaiy.captcha.constant.Constants;
import cn.kdaiy.captcha.enums.CaptchaTypeEnum;
import cn.kdaiy.captcha.enums.RepCodeEnum;
import cn.kdaiy.captcha.service.CacheService;
import cn.kdaiy.captcha.service.CaptchaService;
import cn.kdaiy.captcha.utils.ImageUtils;
import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.core.service.SysCaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;
import org.springframework.util.FileCopyUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static cn.kdaiy.captcha.service.CacheService.REDIS_CAPTCHA_KEY;


/**
 * @author: nnd
 * @date: 2024/10/9 14:37:26
 * @version: v1.0
 */
@Slf4j
@Component("CaptchaService")
@EnableConfigurationProperties(AjCaptchaProperties.class)
@ConditionalOnProperty(name = "app.captcha.type", havingValue = "aj")
@Order(1)
public class AjCaptchaServiceImpl implements SysCaptchaService {

    @Value("${app.captcha.cache-type}")
    private String captchaCacheType;

    @Resource
    private CacheService captchaCacheService;

    @Resource
    private AjCaptchaProperties ajConfig;

    private CaptchaService captchaService;

    @PostConstruct
    public void init() {
        if (ajConfig == null) {
            throw new RuntimeException("AjCaptcha缺少配置信息。");
        } else if (ajConfig.getType().equals(CaptchaTypeEnum.BLOCKPUZZLE)) {
            captchaService = new BlockPuzzleServiceImpl();
        } else if (ajConfig.getType().equals(CaptchaTypeEnum.ROTATEPUZZLE)) {
            captchaService = new RotatePuzzleServiceImpl();
        } else if (ajConfig.getType().equals(CaptchaTypeEnum.CLICKWORD)) {
            captchaService = new ClickWordServiceImpl();
        } else {
            throw new RuntimeException("不支持的验证码类型：" + ajConfig.getType());
        }

        Properties config = new Properties();
        config.put(Constants.CAPTCHA_CACHETYPE, captchaCacheType);
        config.put(Constants.CAPTCHA_WATER_MARK, ajConfig.getWaterMark());
        config.put(Constants.CAPTCHA_FONT_TYPE, ajConfig.getFontType());
        config.put(Constants.CAPTCHA_TYPE, ajConfig.getType().getCodeValue());
        config.put(Constants.CAPTCHA_INTERFERENCE_OPTIONS, ajConfig.getInterferenceOptions());
        config.put(Constants.CAPTCHA_BG_IMG, ajConfig.getCaptBg());
        config.put(Constants.CAPTCHA_ROTATE_BLOCK_IMG, ajConfig.getRotateBlock());
        config.put(Constants.CAPTCHA_SLIDING_BLOCK_IMG, ajConfig.getSlidingBlock());
        config.put(Constants.CAPTCHA_SLIP_OFFSET, ajConfig.getSlipOffset());
        config.put(Constants.CAPTCHA_AES_STATUS, String.valueOf(ajConfig.getAesStatus()));
        config.put(Constants.CAPTCHA_WATER_FONT, ajConfig.getWaterFont());
        config.put(Constants.CAPTCHA_CACAHE_MAX_NUMBER, ajConfig.getCacheNumber());
        config.put(Constants.CAPTCHA_TIMING_CLEAR_SECOND, ajConfig.getTimingClear());

        config.put(Constants.HISTORY_DATA_CLEAR_ENABLE, ajConfig.isHistoryDataClearEnable() ? "1" : "0");

        config.put(Constants.REQ_FREQUENCY_LIMIT_ENABLE, ajConfig.isReqFrequencyLimitEnable() ? "1" : "0");
        config.put(Constants.REQ_GET_LOCK_LIMIT, ajConfig.getReqGetLockLimit() + "");
        config.put(Constants.REQ_GET_LOCK_SECONDS, ajConfig.getReqGetLockSeconds() + "");
        config.put(Constants.REQ_GET_MINUTE_LIMIT, ajConfig.getReqGetMinuteLimit() + "");
        config.put(Constants.REQ_CHECK_MINUTE_LIMIT, ajConfig.getReqCheckMinuteLimit() + "");
        config.put(Constants.REQ_VALIDATE_MINUTE_LIMIT, ajConfig.getReqVerifyMinuteLimit() + "");

        config.put(Constants.CAPTCHA_FONT_SIZE, ajConfig.getFontSize() + "");
        config.put(Constants.CAPTCHA_FONT_STYLE, ajConfig.getFontStyle() + "");
        config.put(Constants.CAPTCHA_WORD_COUNT, ajConfig.getClickWordCount() + "");

        initializeBaseMap(config);
        captchaService.setCacheService(captchaCacheService);
        captchaService.init(config);

        log.info("AJ验证码服务初始化成功，验证码类型：{}", ajConfig.getType());
    }

    @Override
    public Response<?> getCaptcha(Serializable captcha) {
        if (captcha == null) {
            return RepCodeEnum.NULL_ERROR.parseError("captchaVO");
        }
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        if (StringUtils.isEmpty(captchaVO.getCaptchaType())) {
            return RepCodeEnum.NULL_ERROR.parseError("验证码类型");
        }
        if (captchaService == null){
            return RepCodeEnum.PARAM_TYPE_ERROR.parseError("验证码类型");
        }
        return captchaService.getCaptcha(captchaVO);
    }

    public Response<?> check(Serializable captcha) {
        if (captcha == null) {
            return RepCodeEnum.NULL_ERROR.parseError("captchaVO");
        }
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        if (StringUtils.isEmpty(captchaVO.getCaptchaType())) {
            return RepCodeEnum.NULL_ERROR.parseError("验证码类型");
        }
        if (StringUtils.isEmpty(captchaVO.getToken())) {
            return RepCodeEnum.NULL_ERROR.parseError("token");
        }
        if (captchaService == null){
            return RepCodeEnum.PARAM_TYPE_ERROR.parseError("验证码类型");
        }
        return captchaService.check(captchaVO);
    }

    @Override
    public Response<?> verification(String captcha, String clientId) {
        if (StringUtils.isEmpty(captcha)) {
            return RepCodeEnum.NULL_ERROR.parseError("二次校验参数");
        }
        try {
            String codeKey = String.format(REDIS_CAPTCHA_KEY, captcha);
            if (captchaCacheService.exists(codeKey)) {
                return Response.error(RepCodeEnum.API_CAPTCHA_INVALID.getDesc());
            }
            //二次校验取值后，即刻失效
            captchaCacheService.delete(codeKey);
        } catch (Exception e) {
            log.error("验证码坐标解析失败", e);
            return Response.error(e.getMessage());
        }
        return Response.success();
    }


    /**
     * 如果配置自定义了图片，且为classpath下的资源，初始化图片
     * @param config
     */
    private void initializeBaseMap(Properties config) {
        if (StringUtils.startsWithIgnoreCase(config.getProperty(Constants.CAPTCHA_BG_IMG), "classpath:")) {
            // 自定义图片后，不再初始化默认图片
            config.put(Constants.CAPTCHA_INIT_ORIGINAL, "true");
            // 初始化全局背景图片
            ImageUtils.cacheCaptBgImage(getResourcesImagesFile(config.getProperty(Constants.CAPTCHA_BG_IMG) + "/*.png"));
        }
        // 初始化旋转图片
        if (captchaService.captchaType().equals(CaptchaTypeEnum.ROTATEPUZZLE.getCodeValue()) &&
                StringUtils.startsWithIgnoreCase(config.getProperty(Constants.CAPTCHA_ROTATE_BLOCK_IMG), "classpath:")) {
            config.put(Constants.CAPTCHA_INIT_ROTATE_BLOCK, "true");
            ImageUtils.cacheRotateBlock(getResourcesImagesFile(config.getProperty(Constants.CAPTCHA_ROTATE_BLOCK_IMG) + "/*.png"));
        }
        // 初始化滑动图片块
        if (captchaService.captchaType().equals(CaptchaTypeEnum.BLOCKPUZZLE.getCodeValue()) &&
                StringUtils.startsWithIgnoreCase(config.getProperty(Constants.CAPTCHA_SLIDING_BLOCK_IMG), "classpath:")) {
            config.put(Constants.CAPTCHA_INIT_SLIDING_BLOCK, "true");
            ImageUtils.cacheSlidingBlock(getResourcesImagesFile(config.getProperty(Constants.CAPTCHA_SLIDING_BLOCK_IMG) + "/*.png"));
        }
    }

    /**
     * 通过Spring提供的工具类遍历resource下的图片资源
     * @param path
     * @return
     */
    public static Map<String, String> getResourcesImagesFile(String path) {
        Map<String, String> imgMap = new HashMap<>();
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            org.springframework.core.io.Resource[] resources = resolver.getResources(path);
            for (org.springframework.core.io.Resource resource : resources) {
                byte[] bytes = FileCopyUtils.copyToByteArray(resource.getInputStream());
                String string = Base64Utils.encodeToString(bytes);
                String filename = resource.getFilename();
                imgMap.put(filename, string);
            }
        } catch (Exception e) {
            log.error("获取资源图片异常！", e);
        }
        return imgMap;
    }
}
