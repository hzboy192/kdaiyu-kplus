package cn.kdaiy.captcha.constant;

/**
 * @author: nnd
 * @date: 2024/10/9 10:14:04
 * @version: v1.0
 */
public interface Constants {
    /**
     * 滑块底图路径
     */
    String CAPTCHA_BG_IMG = "captcha.bg.img";

    /***
     * 旋转抠图
     */
    String CAPTCHA_ROTATE_BLOCK_IMG = "captcha.rotate.block";
    /***
     * 滑动抠图
     */
    String CAPTCHA_SLIDING_BLOCK_IMG = "captcha.sliding.block";
    /**
     * 缓存local/redis...
     */
    String CAPTCHA_CACHETYPE = "captcha.cacheType";

    /**
     * 右下角水印文字(我的水印)
     */
    String CAPTCHA_WATER_MARK = "captcha.water.mark";

    /**
     * 点选文字验证码的文字字体(宋体)
     */
    String CAPTCHA_FONT_TYPE = "captcha.font.type";
    String CAPTCHA_FONT_STYLE = "captcha.font.style";
    String CAPTCHA_FONT_SIZE = "captcha.font.size";

    /**
     * 验证码类型default两种都实例化。
     */
    String CAPTCHA_TYPE = "captcha.type";

    /**
     * 滑动干扰项(0/1/2)
     */
    String CAPTCHA_INTERFERENCE_OPTIONS = "captcha.interference.options";

    /**
     * 底图自定义初始化
     */
    String CAPTCHA_INIT_ORIGINAL = "captcha.init.original";

    /**
     * 底图旋转图块自定义
     */
    String CAPTCHA_INIT_ROTATE_BLOCK = "captcha.init.rotate.block";

    /**
     * 滑动图块自定义
     */
    String CAPTCHA_INIT_SLIDING_BLOCK = "captcha.init.sliding.block";

    /**
     * 滑动误差偏移量
     */
    String CAPTCHA_SLIP_OFFSET = "captcha.slip.offset";

    /**
     * aes加密开关
     */
    String CAPTCHA_AES_STATUS = "captcha.aes.status";

    /**
     * 右下角水印字体(宋体)
     */
    String CAPTCHA_WATER_FONT = "captcha.water.font";

    /**
     * local缓存的阈值
     */
    String CAPTCHA_CACAHE_MAX_NUMBER = "captcha.cache.number";

    /**
     * 定时清理过期local缓存，秒
     */
    String CAPTCHA_TIMING_CLEAR_SECOND = "captcha.timing.clear";

    /**
     * 历史资源清除开关 0禁用,1 开启
     */
    String HISTORY_DATA_CLEAR_ENABLE = "captcha.history.data.clear.enable";

    /**
     * 接口限流开关 0禁用 1启用
     */
    String REQ_FREQUENCY_LIMIT_ENABLE = "captcha.req.frequency.limit.enable";

    /**
     * get 接口 一分钟请求次数限制
     */
    String REQ_GET_MINUTE_LIMIT = "captcha.req.get.minute.limit";

    /**
     * 验证失败后，get接口锁定时间
     */
    String REQ_GET_LOCK_LIMIT = "captcha.req.get.lock.limit";
    /**
     * 验证失败后，get接口锁定时间
     */
    String REQ_GET_LOCK_SECONDS = "captcha.req.get.lock.seconds";

    /**
     * verify 接口 一分钟请求次数限制
     */
    String REQ_VALIDATE_MINUTE_LIMIT = "captcha.req.verify.minute.limit";
    /**
     * check接口 一分钟请求次数限制
     */
    String REQ_CHECK_MINUTE_LIMIT = "captcha.req.check.minute.limit";

    /***
     * 点选文字个数
     */
    String CAPTCHA_WORD_COUNT = "captcha.word.count";
}
