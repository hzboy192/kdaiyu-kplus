package cn.kdaiy.captcha.utils;

import cn.kdaiy.captcha.constant.Constants;
import cn.kdaiy.common.basic.utils.RandomUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: peng_hao
 * @date: 2024/10/9 11:00:07
 * @version: v1.0
 */
@Slf4j
public class ImageUtils {
    // 验证码背景图片
    private static final Map<String, String> captBgCacheMap = new ConcurrentHashMap<>();
    // 旋转验证码抠图图片
    private static final Map<String, String> captRotateBolockCacheMap = new ConcurrentHashMap<>();
    // 滑动验证码拼块图片
    private static final Map<String, String> captSlidingBlockCacheMap = new ConcurrentHashMap<>();

    // 初始化的图片资源
    public static void cacheBgImage(final Properties config) {
        // 背景图片为所有验证码共有，每个验证码服务都会初始化，避免重复执行。
        if (captBgCacheMap.isEmpty()) {
            // 背景图片
            String bgImg = config.getProperty(Constants.CAPTCHA_BG_IMG);
            if (StringUtils.isNotBlank(bgImg)) {
                captBgCacheMap.putAll(getImagesFile(bgImg));
                log.info("初始化自定义底图路径:{}", bgImg);
            } else {
                captBgCacheMap.putAll(getResourcesImagesFile("images/captBg/", "bg{}.png", 9));
                log.info("初始化jar资源图路径:{}", "images/captBg/bg{}.png");
            }
        }
    }

    public static void cacheCaptBgImage(Map<String, String> imageMap) {
        captBgCacheMap.putAll(imageMap);
        log.info("自定义背景图片初始化完毕，缓存图片:{}", imageMap.keySet());
    }

    public static void cacheRotateBlock(Map<String, String> imageMap) {
        captRotateBolockCacheMap.putAll(imageMap);
        log.info("自定义旋转图片初始化完毕，缓存图片:{}", imageMap.keySet());
    }

    public static void cacheSlidingBlock(Map<String, String> imageMap) {
        captSlidingBlockCacheMap.putAll(imageMap);
        log.info("自定义滑动图片块完毕，缓存图片:{}", imageMap.keySet());
    }

    // public static BufferedImage getRotate() {
    //     String[] strings = fileNameMap.get(CaptchaBaseMapEnum.ROTATE.getCodeValue());
    //     if (null == strings || strings.length == 0) {
    //         return null;
    //     }
    //     Integer randomInt = RandomUtils.getRandomInt(0, strings.length);
    //     String s = originalRotateCacheMap.get(strings[randomInt]);
    //     return getBase64StrToImage(s);
    // }
    //
    // public static String getRotateBlock() {
    //     String[] strings = fileNameMap.get(CaptchaBaseMapEnum.ROTATE_BLOCK.getCodeValue());
    //     if (null == strings || strings.length == 0) {
    //         return null;
    //     }
    //     Integer randomInt = RandomUtils.getRandomInt(0, strings.length);
    //     String s = rotateBlockCacheMap.get(strings[randomInt]);
    //     return s;
    // }

    public static BufferedImage getRandomCaptchaImageBg() {
        if (captBgCacheMap.isEmpty()) {
            return null;
        }
        Integer randomInt = RandomUtils.getRandomInt(0, captBgCacheMap.size());
        String keyStr = captBgCacheMap.keySet().toArray(new String[0])[randomInt];
        String s = captBgCacheMap.get(keyStr);
        return getBase64StrToImage(s);
    }

    public static String getRotateBlock() {
        if (captRotateBolockCacheMap.isEmpty()) {
            return null;
        }
        Integer randomInt = RandomUtils.getRandomInt(0, captRotateBolockCacheMap.size());
        String keyStr = captRotateBolockCacheMap.keySet().toArray(new String[0])[randomInt];
        return captRotateBolockCacheMap.get(keyStr);
    }

    public static String getSlidingBlock() {
        if (captSlidingBlockCacheMap.isEmpty()) {
            return null;
        }
        Integer randomInt = RandomUtils.getRandomInt(0, captSlidingBlockCacheMap.size());
        String keyStr = captSlidingBlockCacheMap.keySet().toArray(new String[0])[randomInt];
        return captSlidingBlockCacheMap.get(keyStr);
    }

    /**
     * 图片转base64 字符串
     *
     * @param templateImage  图片
     * @return String
     */
    public static String getImageToBase64Str(BufferedImage templateImage) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(templateImage, "png", baos);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
        byte[] bytes = baos.toByteArray();

        Base64.Encoder encoder = Base64.getEncoder();

        return encoder.encodeToString(bytes).trim();
    }

    /**
     * base64 字符串转图片
     *
     * @param base64String base64
     * @return BufferedImage
     */
    public static BufferedImage getBase64StrToImage(String base64String) {
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] bytes = decoder.decode(base64String);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
            return ImageIO.read(inputStream);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }


    public static Map<String, String> getResourcesImagesFile(String path, String fileNamePattern, int maxSerial) {
        // 默认提供六张底图
        Map<String, String> imgMap = new HashMap<>();
        ClassLoader classLoader = ImageUtils.class.getClassLoader();
        for (int i = 1; i <= maxSerial; i++) {
            String filePath = StringUtils.format(path + "/" + fileNamePattern, i);
            InputStream resourceAsStream = classLoader.getResourceAsStream(filePath);
            byte[] bytes = new byte[0];
            try {
                bytes = copyToByteArray(resourceAsStream);
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
            String string = Base64.getEncoder().encodeToString(bytes);
            String filename = String.valueOf(i).concat(".png");
            imgMap.put(filename, string);
        }
        return imgMap;
    }

    public static Map<String, String> getImagesFile(String path) {
        Map<String, String> imgMap = new HashMap<>();
        File file = new File(path);
        if (!file.exists()) {
            return new HashMap<>();
        }
        File[] files = file.listFiles();
        if (files == null || files.length == 0) {
            return new HashMap<>();
        }
        Arrays.stream(files).forEach(item -> {
            try {
                FileInputStream fileInputStream = new FileInputStream(item);
                byte[] bytes = copyToByteArray(fileInputStream);
                String string = Base64.getEncoder().encodeToString(bytes);
                imgMap.put(item.getName(), string);
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
        });
        return imgMap;
    }

    private static byte[] copyToByteArray(InputStream in) throws IOException {
        if (in == null) {
            return new byte[0];
        } else {
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            int byteCount = 0;
            byte[] buffer = new byte[4096];

            int bytesRead;
            for (boolean var4 = true; (bytesRead = in.read(buffer)) != -1; byteCount += bytesRead) {
                out.write(buffer, 0, bytesRead);
            }

            out.flush();
            return out.toByteArray();
        }
    }

}
