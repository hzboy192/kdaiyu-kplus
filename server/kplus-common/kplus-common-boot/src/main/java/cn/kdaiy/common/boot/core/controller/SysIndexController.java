package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.config.AppConfig;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页
 *
 * 
 */
@RestController
public class SysIndexController
{
    /**
     * 访问首页，提示语
     */
    @RequestMapping(value = {"", "/"}, produces = "text/plain;charset=UTF-8")
    public String index()
    {
        return StringUtils.format("欢迎使用{}系统，当前版本：v{}，请通过前端地址访问。", AppConfig.name, AppConfig.version);
    }
}
