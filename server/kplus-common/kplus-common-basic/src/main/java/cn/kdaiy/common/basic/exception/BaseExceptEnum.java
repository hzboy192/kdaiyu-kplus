package cn.kdaiy.common.basic.exception;

/**
 * 异常类型接口类
 *
 * @author: peng_hao
 * @date: 2025/1/22 10:30:26
 * @version: v1.0
 */
public interface BaseExceptEnum {
    
        /**
        * 获取异常编码
        *
        * @return 异常编码
        */
        Integer getCode();
    
        /**
        * 获取异常信息
        *
        * @return 异常信息
        */
        String getMessage();
}
