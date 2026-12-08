package cn.kdaiy.captcha.service.impl;

import cn.kdaiy.captcha.constant.Constants;
import cn.kdaiy.captcha.enums.CaptchaTypeEnum;
import cn.kdaiy.captcha.enums.RepCodeEnum;
import cn.kdaiy.captcha.service.AbstractCaptchaService;
import cn.kdaiy.captcha.utils.ImageUtils;
import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.Properties;

/**
 * 旋转验证码
 *
 * @author: nnd
 * @date: 2024/10/9 14:41:08
 * @version: v1.0
 */
@Slf4j
public class RotatePuzzleServiceImpl extends AbstractCaptchaService {

    @Override
    public String captchaType() {
        return CaptchaTypeEnum.ROTATEPUZZLE.getCodeValue();
    }

    @Override
    public void init(Properties config) {
        super.init(config);
        // 若没有配置classpath资源初始化，加载外部资源，如未配加载jar中的资源图片
        boolean aBoolean = Boolean.parseBoolean(config.getProperty(Constants.CAPTCHA_INIT_ROTATE_BLOCK));
        if (!aBoolean) {
            // 滑动拼图
            String rotateBlockImg = config.getProperty(Constants.CAPTCHA_ROTATE_BLOCK_IMG);
            if (StringUtils.isNotBlank(rotateBlockImg)) {
                ImageUtils.cacheRotateBlock(ImageUtils.getImagesFile(rotateBlockImg));
                log.info("初始化自定义滑动方块图路径:{}", rotateBlockImg);
            } else {
                ImageUtils.cacheRotateBlock(ImageUtils.getResourcesImagesFile("images/rotateBlock/", "{}.png", 1));
                log.info("初始化jar资源图路径:{}", "images/rotateBlock/{}.png");
            }
        }
    }

    @Override
    public void destroy(Properties config) {
        log.info("start-clear-history-data:{}", captchaType());
    }

    @Override
    public Response<?> getCaptcha(Serializable captcha) {
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        Response<?> r = super.getCaptcha(captchaVO);
        if (!validatedReq(r)) {
            return r;
        }
        //原生图片
        BufferedImage randomCaptchaImageBg = ImageUtils.getRandomCaptchaImageBg();
        if (null == randomCaptchaImageBg) {
            log.error("旋转拼图底图未初始化成功，请检查路径");
            return Response.error(RepCodeEnum.API_CAPTCHA_BASEMAP_NULL.getDesc());
        }

        //抠图图片
        String rotateBlockImageBase64 = ImageUtils.getRotateBlock();
        BufferedImage rotateBlockImage = ImageUtils.getBase64StrToImage(rotateBlockImageBase64);
        if (null == rotateBlockImage) {
            log.error("旋转拼图旋转块底图未初始化成功，请检查路径");
            return Response.error(RepCodeEnum.API_CAPTCHA_BASEMAP_NULL.getDesc());
        }
        CaptchaVO captchaResult = rotateImageInfo(randomCaptchaImageBg, rotateBlockImage);
        if (captcha == null
                || StringUtils.isBlank(captchaResult.getJigsawImageBase64())
                || StringUtils.isBlank(captchaResult.getOriginalImageBase64())) {
            return Response.error(RepCodeEnum.API_CAPTCHA_ERROR.getDesc());
        }
        captchaResult.setClientUid(captchaVO.getClientUid());
        return Response.success(captcha);
    }

    @Override
    public Response<?> check(Serializable captcha) {
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        Response<?> r = super.check(captchaVO);
        if (!validatedReq(r)) {
            return r;
        }
        return Response.success();
    }

    public CaptchaVO rotateImageInfo(BufferedImage backgroundImage, BufferedImage rotateBlockImage) {
        try {
            CaptchaVO dataVO = new CaptchaVO();
            dataVO.setOriginalImageBase64(ImageUtils.getImageToBase64Str(backgroundImage).replaceAll("\r|\n", ""));
            dataVO.setJigsawImageBase64(ImageUtils.getImageToBase64Str(rotateBlockImage).replaceAll("\r|\n", ""));
            return dataVO;
        } catch (Exception e) {
            log.error("验证码切图异常", e);
            return null;
        }
    }
}
