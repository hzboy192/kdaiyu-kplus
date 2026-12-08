# kplus-common-msg

## 模块简介
`kplus-common-msg` 模块处理消息和通知服务。它提供通过各种渠道发送和接收消息的功能。

## 模块依赖

依赖模块：kplus-common-boot 模块

### 参数配置：

- sys.sms.aliyun.accessKeyId 短信api accessKeyId
- sys.sms.aliyun.accessKeySecret 短信api accessKeySecret
- sys.sms.aliyun.signName 签名
- sys.sms.aliyun.templateCode 短信模板
- sys.sms.expire-time 短信验证码有效期，默认5分钟
- sys.sms.aliyun.endpoint 短信api endpoint(默认dysmsapi.aliyuncs.com)

- sys.mail.host 邮箱服务器
- sys.mail.username 账号
- sys.mail.password 密码
- sys.mail.port 邮箱服务器端口, 默认25
- sys.mail.protocol 邮箱服务器协议smtp/imap， 默认smtp
- sys.mail.captcha.expire-time 验证码有效期， 默认5分钟

### 模版配置

- email_verify_code 邮箱验证码模版CODE

## 特性
- 短信发送和接收
- 邮件通知
- 推送通知
- 与第三方消息服务的集成
