package cn.kdaiy.msg.service;

import cn.kdaiy.msg.vo.MessageVo;

/**
 * 消息服务类
 *
 * @author: peng_hao
 * @date: 2025/1/13 14:54:40
 * @version: v1.0
 */
public interface MsgService {

    /**
     * 发送验证码
     * @param messageVo 消息内容
     */
    void sendVerificationCode(MessageVo messageVo);

    
    /**
     * 发送邮件
     * @param messageVo   消息内容
     */
    void sendMessage(MessageVo messageVo);
}
