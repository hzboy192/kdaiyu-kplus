package cn.kdaiy.common.basic.exception;

import cn.kdaiy.common.basic.Constants;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class BizException extends RuntimeException {

    /**
     * 错误码，前三位一般http状态码，比如400，500等等，后面还可以在跟3位业务码，如400101，400102等
     */
    private Integer code = Constants.HTTP_STATUS_BIZ_ERROR;

    /**
     * 需要返回的数据
     */
    private Serializable data;


    public BizException() {
        super("业务异常，错误码：" + Constants.HTTP_STATUS_BIZ_ERROR);
    }

    public BizException(BaseExceptEnum be) {
        super(be.getMessage());
        this.code = be.getCode();
    }

    public BizException(BaseExceptEnum be, Serializable data) {
        super(be.getMessage());
        this.code = be.getCode();
        this.data = data;
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;

    }

    public BizException(Integer code, Serializable data, String message) {
        super(message);
        this.code = code;
        this.data = data;
    }

    public BizException(Serializable data, String message) {
        super(message);
        this.data = data;
    }
    
    public BizException(String message) {
        super(message);
    }

    public BizException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

}