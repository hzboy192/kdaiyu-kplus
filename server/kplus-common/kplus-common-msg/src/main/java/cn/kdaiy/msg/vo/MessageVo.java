package cn.kdaiy.msg.vo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 消息信息
 *
 * @author: frn
 * @date: 2025/6/18 16:11:55
 * @version: v1.0
 */
@Data
public class MessageVo {
    /**
     * 发送方
     */
    private String from;
    /**
     * 接收方（加密传输）
     */
    @NotEmpty(message = "to不能为空！")
    private String to;
    /**
     * 验证码
     */
    private String code;
    /**
     * 验证码类型
     */
    private String type;
    /**
     * 主题
     */
    private String subject;
    
     /**
     *  内容
     */
    private String content;

    /**
     * 签名
     */
    private  String signName;
    /**
     * 模板code
     */
    private  String templateCode;
}
