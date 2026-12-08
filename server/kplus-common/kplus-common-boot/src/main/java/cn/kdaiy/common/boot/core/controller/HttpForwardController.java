package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.utils.http.HttpUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP请求转发控制器
 * 用于前端调用第三方服务的转发支持
 */
@RestController
@RequestMapping("/http/forward")
public class HttpForwardController {

    /**
     * 转发GET请求
     * <p>
     * headers 请求头中的变量如果要传递给目标URL，名称用x-forward-header-{name}的格式进行传递，
     * 例如x-forward-header-token
     * </p>
     * @param url     目标URL
     * @param params  请求参数
     * @param headers 请求头
     * @return 响应结果
     */
    @GetMapping("/get")
    public Response<?> forwardGet(@RequestParam String url, @RequestParam(required = false) String params, @RequestHeader(required = false) Map<String, String> headers) {
        try {
            if (StringUtils.isBlank(url)) {
                return Response.error("URL不能为空!");
            }
            String result = HttpUtils.sendGet(url, params != null ? params : "", headers != null ? headers : new HashMap<>());
            return Response.success(result);
        } catch (Exception e) {
            return Response.error("请求转发失败: " + e.getMessage());
        }
    }

    /**
     * 转发POST请求
     *<p>
     * headers 请求头中的变量如果要传递给目标URL，名称用x-forward-header-{name}的格式进行传递，
     * 例如x-forward-header-token
     * </p>
     * @param url     目标URL
     * @param body    请求体
     * @param headers 请求头
     * @return 响应结果
     */
    @PostMapping("/post")
    public Response<?> forwardPost(@RequestParam String url, @RequestBody(required = false) String body, @RequestHeader(required = false) Map<String, String> headers) {
        try {
            if (StringUtils.isBlank(url)) {
                return Response.error("URL不能为空!");
            }
            String result = HttpUtils.sendPost(url, body != null ? body : "", headers != null ? headers : new HashMap<>());
            return Response.success(result);
        } catch (Exception e) {
            return new Response<>(500, "请求转发失败: " + e.getMessage());
        }
    }

    /**
     * 通用HTTP请求转发
     * <p>
     * headers 请求头中的变量如果要传递给目标URL，名称用x-forward-header-{name}的格式进行传递，
     * 例如x-forward-header-token
     * </p>
     * @param method  请求方法 (GET, POST, PUT, DELETE等)
     * @param url     目标URL
     * @param params  请求参数
     * @param body    请求体
     * @param headers 请求头
     * @return 响应结果
     */
    @PostMapping("/send")
    public Response<?> forwardHttp(@RequestParam String method, @RequestParam String url, @RequestParam(required = false) String params, @RequestBody(required = false) String body, @RequestHeader(required = false) Map<String, String> headers) {
        try {
            if (StringUtils.isBlank(url)) {
                return Response.error("URL不能为空！");
            }

            if (StringUtils.isBlank(method)) {
                return Response.error("请求方法不能为空！");
            }
            String result = HttpUtils.sendHttp(method, url, "GET".equalsIgnoreCase(method) ? (params != null ? params : "") : (body != null ? body : ""), headers != null ? headers : new HashMap<>());
            return Response.success(result);
        } catch (Exception e) {
            return Response.error("请求转发失败: " + e.getMessage());
        }
    }
}