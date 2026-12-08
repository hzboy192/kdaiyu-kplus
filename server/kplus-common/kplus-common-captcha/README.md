# 简介

kplus-common-captcha模块移植开源项目[AJ-Captcha][aj-site]实现。适配当前框架, 并实现了redis存储验证码。
同时集成了传统的字符验证码、数学验证码。

## 参考仓库
https://gitee.com/anji-plus/captcha/tree/master

## 技术方案

验证码统计实现SysCaptchaService服务，前端调用获取验证码接口后后的生成验证码并存入redis中。前端用户操作验证码后进行校验（Aj验证码），
通过后提交到后的接口进行业务执行并进行二次验证。

> 注意：数学验证码和字符串验证码用户输入后可不验证，体检后的执行业务时进行验证。

## 验证码配置

### 资源图片配置
resources/images目录中存放验证码需要的图片，其中captBg目录为验证码背景图片。
rotateBlock为旋转验证码的抠图图片，slidingBlock为滑动验证码的方块图片

kplus-common-captcha模块为java工程，resources目录中的图片修改和遍历较为麻烦。
可指放在web项目的resource目录中，也可以配置到项之外的目录中。

### 配置文件配置
```yaml
aj:
  captcha:
    # aes加密坐标开启或者禁用(true|false)
    aes-status: true
    cache-type: redis
    font-size: 25
    font-style: 1
    history-data-clear-enable: false
    # 滑动干扰项(0/1/2)
    interference-options: 2
    sliding-block: classpath:captcha/images/slidingBlock
    rotate-block: classpath:captcha/images/rotateBlock
    capt-bg: classpath:captcha/images/captBg
    req-check-minute-limit: 10
    # 接口请求次数一分钟限制是否开启 true|false
    req-frequency-limit-enable: true
    # 验证失败5次，get接口锁定
    req-get-lock-limit: 5
    # 验证失败后，锁定时间间隔,s
    req-get-lock-seconds: 3600
    # get接口一分钟内请求数限制
    req-get-minute-limit: 10
    # 校验滑动拼图允许误差偏移量(默认5像素)
    slip-offset: 5
    # 验证码类型：default,blockPuzzle(默认),rotatePuzzle,clickWord
    type: default
    # 右下角水印文字(我的水印)
    water-mark: kdaiyu.com
```
[aj-site]: https://ajcaptcha.beliefteam.cn/captcha-doc/

### 使用方法

依赖该模块的应用入口程序需要在application.yaml 中import进去。如果要修改需要将aj-captcha.yaml 拷贝到resource 目录进行编辑覆盖默认配置

```yaml
spring:
  config:
    import:
      - classpath:application-ds.yaml
      - classpath:aj-captcha.yaml
```
