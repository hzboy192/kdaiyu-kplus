package cn.kdaiy.captcha.service.impl;

import cn.kdaiy.captcha.constant.Constants;
import cn.kdaiy.captcha.enums.CaptchaTypeEnum;
import cn.kdaiy.captcha.enums.RepCodeEnum;
import cn.kdaiy.captcha.service.AbstractCaptchaService;
import cn.kdaiy.captcha.utils.ImageUtils;
import cn.kdaiy.captcha.vo.CaptchaVO;
import cn.kdaiy.captcha.vo.PointVO;
import cn.kdaiy.common.basic.utils.RandomUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.basic.utils.uuid.IdUtils;
import cn.kdaiy.common.basic.vo.Response;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.util.Base64;
import java.util.Objects;
import java.util.Properties;
import java.util.Random;

import static cn.kdaiy.captcha.service.CacheService.REDIS_CAPTCHA_KEY;
import static cn.kdaiy.captcha.service.CacheService.REDIS_SECOND_CAPTCHA_KEY;

/**
 * 滑动验证码
 *
 * @author: nnd
 * @date: 2024/10/9 10:28:03
 * @version: v1.0
 */
@Slf4j
public class BlockPuzzleServiceImpl extends AbstractCaptchaService {

    @Override
    public void init(Properties config) {
        super.init(config);
        // 若没有配置classpath资源初始化，加载外部资源，如未配加载jar中的资源图片
        boolean aBoolean = Boolean.parseBoolean(config.getProperty(Constants.CAPTCHA_INIT_SLIDING_BLOCK));
        if (!aBoolean) {
            // 滑动拼图
            String slidingBlockImg = config.getProperty(Constants.CAPTCHA_SLIDING_BLOCK_IMG);
            if (StringUtils.isNotBlank(slidingBlockImg)) {
                ImageUtils.cacheSlidingBlock(ImageUtils.getImagesFile(slidingBlockImg));
                log.info("初始化自定义滑动方块图路径:{}", slidingBlockImg);
            } else {
                ImageUtils.cacheSlidingBlock(ImageUtils.getResourcesImagesFile("images/slidingBlock/", "{}.png", 6));
                log.info("初始化jar资源图路径:{}", "images/slidingBlock/{}.png");
            }
        }
    }

    @Override
    public void destroy(Properties config) {
        log.info("start-clear-history-data:{}", captchaType());
    }

    @Override
    public Response<?> getCaptcha(Serializable captchaSerializable) {
        Response<?> r = super.getCaptcha(captchaSerializable);
        CaptchaVO captchaVO = (CaptchaVO) captchaSerializable;
        if (!validatedReq(r)) {
            return r;
        }
        // 原生图片
        BufferedImage randomCaptchaImageBg = ImageUtils.getRandomCaptchaImageBg();
        if (null == randomCaptchaImageBg) {
            log.error("滑动底图未初始化成功，请检查路径");
            return Response.error(RepCodeEnum.API_CAPTCHA_BASEMAP_NULL.getDesc());
        }
        // 设置水印
        Graphics backgroundGraphics = randomCaptchaImageBg.getGraphics();
        int width = randomCaptchaImageBg.getWidth();
        int height = randomCaptchaImageBg.getHeight();
        backgroundGraphics.setFont(waterMarkFont);
        backgroundGraphics.setColor(Color.white);
        backgroundGraphics.drawString(waterMark, width - getEnOrChLength(waterMark), height - (HAN_ZI_SIZE / 2) + 7);

        // 抠图图片
        String jigsawImageBase64 = ImageUtils.getSlidingBlock();
        BufferedImage jigsawImage = ImageUtils.getBase64StrToImage(jigsawImageBase64);
        if (null == jigsawImage) {
            log.error("滑动底图未初始化成功，请检查路径");
            return Response.error(RepCodeEnum.API_CAPTCHA_BASEMAP_NULL.getDesc());
        }
        CaptchaVO captcha = pictureTemplatesCut(randomCaptchaImageBg, jigsawImage, jigsawImageBase64);
        if (captcha == null
                || StringUtils.isBlank(captcha.getJigsawImageBase64())
                || StringUtils.isBlank(captcha.getOriginalImageBase64())) {
            return Response.error(RepCodeEnum.API_CAPTCHA_ERROR.getDesc());
        }
        captcha.setClientUid(captchaVO.getClientUid());
        return Response.success(captcha);
    }

    @Override
    public String captchaType() {
        return CaptchaTypeEnum.BLOCKPUZZLE.getCodeValue();
    }

    @Override
    public Response<?> check(Serializable captcha) {
        CaptchaVO captchaVO = (CaptchaVO) captcha;
        Response<?> r = super.check(captchaVO);
        if (!validatedReq(r)) {
            return r;
        }
        // 取坐标信息
        String codeKey = String.format(REDIS_CAPTCHA_KEY, captchaVO.getToken());
        if (!cacheService.exists(codeKey)) {
            return Response.bizError(RepCodeEnum.API_CAPTCHA_INVALID, RepCodeEnum.API_CAPTCHA_INVALID.getDesc());
        }
        String s = cacheService.get(codeKey);
        // 验证码只用一次，即刻失效
        cacheService.delete(codeKey);
        PointVO point = null;
        PointVO point1 = null;
        String pointJson = null;
        try {
            point = JSONObject.parseObject(s, PointVO.class);
            // aes解密
            pointJson = decrypt(captchaVO.getPointJson(), point.getSecretKey());
            point1 = JSONObject.parseObject(pointJson, PointVO.class);
        } catch (Exception e) {
            log.error("验证码坐标解析失败", e);
            afterValidateFail(captchaVO);
            return Response.error(e.getMessage());
        }
        if (point.x - Integer.parseInt(slipOffset) > point1.x
                || point1.x > point.x + Integer.parseInt(slipOffset)
                || point.y != point1.y) {
            afterValidateFail(captchaVO);
            return Response.bizError(RepCodeEnum.API_CAPTCHA_COORDINATE_ERROR,
                    RepCodeEnum.API_CAPTCHA_COORDINATE_ERROR.getDesc());
        }
        // 校验成功，将信息存入缓存
        String secretKey = point.getSecretKey();
        String value = null;
        try {
            value = AESUtils.encrypt(captchaVO.getToken().concat("---").concat(pointJson), secretKey);
        } catch (Exception e) {
            log.error("AES加密失败", e);
            afterValidateFail(captchaVO);
            return Response.error(e.getMessage());
        }
        String secondKey = String.format(REDIS_SECOND_CAPTCHA_KEY, value);
        cacheService.set(secondKey, captchaVO.getToken(), EXPIRESIN_THREE);
        captchaVO.setResult(true);
        captchaVO.resetClientFlag();
        return Response.success(captchaVO);
    }

    /**
     * 根据模板切图
     *
     * @throws Exception
     */
    public CaptchaVO pictureTemplatesCut(BufferedImage originalImage, BufferedImage jigsawImage,
            String jigsawImageBase64) {
        try {
            CaptchaVO dataVO = new CaptchaVO();

            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            int jigsawWidth = jigsawImage.getWidth();
            int jigsawHeight = jigsawImage.getHeight();

            // 随机生成拼图坐标
            PointVO point = generateJigsawPoint(originalWidth, originalHeight, jigsawWidth, jigsawHeight);
            int x = point.getX();
            int y = point.getY();

            // 生成新的拼图图像
            BufferedImage newJigsawImage = new BufferedImage(jigsawWidth, jigsawHeight, jigsawImage.getType());
            Graphics2D graphics = newJigsawImage.createGraphics();

            int bold = 5;
            // 如果需要生成RGB格式，需要做如下配置,Transparency 设置透明
            newJigsawImage = graphics.getDeviceConfiguration().createCompatibleImage(jigsawWidth, jigsawHeight,
                    Transparency.TRANSLUCENT);
            // 新建的图像根据模板颜色赋值,源图生成遮罩
            cutByTemplate(originalImage, jigsawImage, newJigsawImage, x, 0);
            if (captchaInterferenceOptions > 0) {
                int position = 0;
                if (originalWidth - x - 5 > jigsawWidth * 2) {
                    // 在原扣图右边插入干扰图
                    position = RandomUtils.getRandomInt(x + jigsawWidth + 5, originalWidth - jigsawWidth);
                } else {
                    // 在原扣图左边插入干扰图
                    position = RandomUtils.getRandomInt(100, x - jigsawWidth - 5);
                }
                while (true) {
                    String s = ImageUtils.getSlidingBlock();
                    if (!jigsawImageBase64.equals(s)) {
                        interferenceByTemplate(originalImage, Objects.requireNonNull(ImageUtils.getBase64StrToImage(s)),
                                position, 0);
                        break;
                    }
                }
            }
            if (captchaInterferenceOptions > 1) {
                while (true) {
                    String s = ImageUtils.getSlidingBlock();
                    if (!jigsawImageBase64.equals(s)) {
                        Integer randomInt = RandomUtils.getRandomInt(jigsawWidth, 100 - jigsawWidth);
                        interferenceByTemplate(originalImage, Objects.requireNonNull(ImageUtils.getBase64StrToImage(s)),
                                randomInt, 0);
                        break;
                    }
                }
            }

            // 设置“抗锯齿”的属性
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setStroke(new BasicStroke(bold, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL));
            graphics.drawImage(newJigsawImage, 0, 0, null);
            graphics.dispose();
            ByteArrayOutputStream os = new ByteArrayOutputStream();// 新建流。
            ImageIO.write(newJigsawImage, IMAGE_TYPE_PNG, os);// 利用ImageIO类提供的write方法，将bi以png图片的数据模式写入流。
            byte[] jigsawImages = os.toByteArray();

            ByteArrayOutputStream oriImagesOs = new ByteArrayOutputStream();// 新建流。
            ImageIO.write(originalImage, IMAGE_TYPE_PNG, oriImagesOs);// 利用ImageIO类提供的write方法，将bi以jpg图片的数据模式写入流。
            byte[] oriCopyImages = oriImagesOs.toByteArray();
            Base64.Encoder encoder = Base64.getEncoder();
            dataVO.setOriginalImageBase64(encoder.encodeToString(oriCopyImages).replaceAll("\r|\n", ""));
            // point信息不传到前端，只做后端check校验
            // dataVO.setPoint(point);
            dataVO.setJigsawImageBase64(encoder.encodeToString(jigsawImages).replaceAll("\r|\n", ""));
            dataVO.setToken(IdUtils.fastSimpleUUID());
            dataVO.setSecretKey(point.getSecretKey());
            // base64StrToImage(encoder.encodeToString(oriCopyImages), "D:\\原图.png");
            // base64StrToImage(encoder.encodeToString(jigsawImages), "D:\\滑动.png");

            // 将坐标信息存入redis中
            String codeKey = String.format(REDIS_CAPTCHA_KEY, dataVO.getToken());
            cacheService.set(codeKey, JSON.toJSONString(point), EXPIRESIN_SECONDS);
            log.debug("token：{},point:{}", dataVO.getToken(), JSON.toJSONString(point));
            return dataVO;
        } catch (Exception e) {
            log.error("验证码切图异常", e);
            return null;
        }
    }

    /**
     * 随机生成拼图坐标
     *
     * @param originalWidth
     * @param originalHeight
     * @param jigsawWidth
     * @param jigsawHeight
     * @return
     */
    private static PointVO generateJigsawPoint(int originalWidth, int originalHeight, int jigsawWidth,
            int jigsawHeight) {
        Random random = new Random();
        int widthDifference = originalWidth - jigsawWidth;
        int heightDifference = originalHeight - jigsawHeight;
        int x, y = 0;
        if (widthDifference <= 0) {
            x = 5;
        } else {
            x = random.nextInt(originalWidth - jigsawWidth - 100) + 100;
        }
        if (heightDifference <= 0) {
            y = 5;
        } else {
            y = random.nextInt(originalHeight - jigsawHeight) + 5;
        }
        String key = null;
        if (captchaAesStatus) {
            key = AESUtils.getRandomKeyIv();
        }
        return new PointVO(x, y, key);
    }

    /**
     * @param oriImage      原图
     * @param templateImage 模板图
     * @param newImage      新抠出的小图
     * @param x             随机扣取坐标X
     * @param y             随机扣取坐标y
     * @throws Exception
     */
    private static void cutByTemplate(BufferedImage oriImage, BufferedImage templateImage, BufferedImage newImage,
            int x, int y) {
        // 临时数组遍历用于高斯模糊存周边像素值
        int[][] martrix = new int[3][3];
        int[] values = new int[9];

        int xLength = templateImage.getWidth();
        int yLength = templateImage.getHeight();
        // 模板图像宽度
        for (int i = 0; i < xLength; i++) {
            // 模板图片高度
            for (int j = 0; j < yLength; j++) {
                // 如果模板图像当前像素点不是透明色 copy源文件信息到目标图片中
                int rgb = templateImage.getRGB(i, j);
                if (rgb < 0) {
                    newImage.setRGB(i, j, oriImage.getRGB(x + i, y + j));

                    // 抠图区域高斯模糊
                    readPixel(oriImage, x + i, y + j, values);
                    fillMatrix(martrix, values);
                    oriImage.setRGB(x + i, y + j, avgMatrix(martrix));
                }

                // 防止数组越界判断
                if (i == (xLength - 1) || j == (yLength - 1)) {
                    continue;
                }
                int rightRgb = templateImage.getRGB(i + 1, j);
                int downRgb = templateImage.getRGB(i, j + 1);
                // 描边处理，,取带像素和无像素的界点，判断该点是不是临界轮廓点,如果是设置该坐标像素是白色
                if ((rgb >= 0 && rightRgb < 0) || (rgb < 0 && rightRgb >= 0) || (rgb >= 0 && downRgb < 0)
                        || (rgb < 0 && downRgb >= 0)) {
                    newImage.setRGB(i, j, Color.white.getRGB());
                    oriImage.setRGB(x + i, y + j, Color.white.getRGB());
                }
            }
        }

    }

    /**
     * 干扰抠图处理
     *
     * @param oriImage      原图
     * @param templateImage 模板图
     * @param x             随机扣取坐标X
     * @param y             随机扣取坐标y
     * @throws Exception
     */
    private static void interferenceByTemplate(BufferedImage oriImage, BufferedImage templateImage, int x, int y) {
        // 临时数组遍历用于高斯模糊存周边像素值
        int[][] martrix = new int[3][3];
        int[] values = new int[9];

        int xLength = templateImage.getWidth();
        int yLength = templateImage.getHeight();
        // 模板图像宽度
        for (int i = 0; i < xLength; i++) {
            // 模板图片高度
            for (int j = 0; j < yLength; j++) {
                // 如果模板图像当前像素点不是透明色 copy源文件信息到目标图片中
                int rgb = templateImage.getRGB(i, j);
                if (rgb < 0) {
                    // 抠图区域高斯模糊
                    readPixel(oriImage, x + i, y + j, values);
                    fillMatrix(martrix, values);
                    oriImage.setRGB(x + i, y + j, avgMatrix(martrix));
                }
                // 防止数组越界判断
                if (i == (xLength - 1) || j == (yLength - 1)) {
                    continue;
                }
                int rightRgb = templateImage.getRGB(i + 1, j);
                int downRgb = templateImage.getRGB(i, j + 1);
                // 描边处理，,取带像素和无像素的界点，判断该点是不是临界轮廓点,如果是设置该坐标像素是白色
                if ((rgb >= 0 && rightRgb < 0) || (rgb < 0 && rightRgb >= 0) || (rgb >= 0 && downRgb < 0)
                        || (rgb < 0 && downRgb >= 0)) {
                    oriImage.setRGB(x + i, y + j, Color.white.getRGB());
                }
            }
        }

    }

    private static void readPixel(BufferedImage img, int x, int y, int[] pixels) {
        int xStart = x - 1;
        int yStart = y - 1;
        int current = 0;
        for (int i = xStart; i < 3 + xStart; i++) {
            for (int j = yStart; j < 3 + yStart; j++) {
                int tx = i;
                if (tx < 0) {
                    tx = -tx;

                } else if (tx >= img.getWidth()) {
                    tx = x;
                }
                int ty = j;
                if (ty < 0) {
                    ty = -ty;
                } else if (ty >= img.getHeight()) {
                    ty = y;
                }
                pixels[current++] = img.getRGB(tx, ty);

            }
        }
    }

    private static void fillMatrix(int[][] matrix, int[] values) {
        int filled = 0;
        for (int i = 0; i < matrix.length; i++) {
            int[] x = matrix[i];
            for (int j = 0; j < x.length; j++) {
                x[j] = values[filled++];
            }
        }
    }

    private static int avgMatrix(int[][] matrix) {
        int r = 0;
        int g = 0;
        int b = 0;
        for (int i = 0; i < matrix.length; i++) {
            int[] x = matrix[i];
            for (int j = 0; j < x.length; j++) {
                if (j == 1) {
                    continue;
                }
                Color c = new Color(x[j]);
                r += c.getRed();
                g += c.getGreen();
                b += c.getBlue();
            }
        }
        return new Color(r / 8, g / 8, b / 8).getRGB();
    }

}
