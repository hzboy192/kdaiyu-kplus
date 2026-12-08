package cn.kdaiy.common.boot.aop;


import cn.hutool.core.convert.Convert;
import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.utils.html.EscapeUtil;
import cn.kdaiy.common.basic.vo.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * @description: RestController返回值检查，规范编码风格
 * @author: PengHao
 * @date: 2023/8/8 15:43:10
 * @version: v1.0
 */
@RestControllerAdvice
@Slf4j
public class ResponseBodyChecker implements ResponseBodyAdvice<Object> {

    private static final Integer[] ERR_STATUS = new Integer[]{Constants.HTTP_STATUS_NOT_FOUND, Constants.HTTP_STATUS_ERROR, Constants.HTTP_STATUS_NOT_AUTH_FAILED};

    @Override
    public boolean supports(org.springframework.core.MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, org.springframework.core.MethodParameter returnType, MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof Response) {
            Response<?> res = (Response<?>) body;
            if (ArrayUtils.contains(ERR_STATUS, res.getStatus())) {
                log.error(">> Request error: {}", res.getMessage());
                response.setStatusCode(HttpStatus.valueOf(res.getStatus()));
                return body;
            }
        } else {
            log.warn(">> We suggest you use Response object return result.");
        }
        return body;
    }

    @ExceptionHandler(value = BizException.class)
    @ResponseBody
    public Response<?> bizExceptionHandler(HttpServletRequest req, BizException e) {
        String requestURI = req.getRequestURI();
        log.warn(">> Req '{}' with business exception: {}", requestURI, e.getMessage());
        return Response.bizError(e.getCode(), e.getData(), e.getMessage());
    }


    /**
     * @param req
     * @return Response
     * @description 默认异常处理
     * @author PengHao
     * @date 2023-07-07 15:38:25
     */
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public Response<?> exceptionHandler(HttpServletRequest req, Exception e) {
        String requestURI = req.getRequestURI();
        log.error(">> Req '{}' with System exception: {}", requestURI, e);
        return Response.error("系统发生未知异常！请联系技术人员处理。");
    }

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseBody
    public Response<?> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限校验失败! {}", requestURI, e.getMessage());
        return Response.authenticationFailed(Constants.HTTP_STATUS_NOT_ALLOW, "没有权限，请联系管理员授权");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseBody
    public Response<?> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                           HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不支持'{}'请求! ", requestURI, e.getMethod());
        return Response.error("请求类型不支持！");
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseBody
    public Response<?> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String value = Convert.toStr(e.getValue());
        if (StringUtils.isNotEmpty(value)) {
            value = EscapeUtil.clean(value);
        }
        log.error("请求地址'{}'参数类型不匹配！", requestURI, e);
        return Response.error("请求参数异常！");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseBody
    public Response<?> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}'参数异常! {}", requestURI, e.getMessage());
        return Response.error(StringUtils.format("请求参数{}异常！", e.getParameterName()));
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public Response<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生未知异常！", requestURI, e);
        return Response.error("系统发生未知异常！请联系技术人员处理。");
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseBody
    public Response<?> handleBindException(BindException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String message = e.getFieldError().getDefaultMessage();
        log.error("请求地址'{}',参数验证失败！{}！", requestURI, message);
        return Response.bizError("验证失败！" + message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseBody
    public Response<?> handleMethodArgumentNotValidException(RuntimeException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}', 验证失败！{}", requestURI, e.getMessage());
        return Response.bizError("验证失败!" + e.getMessage());
    }

    /**
     * 缺少路径变量异常
     */
    @ExceptionHandler(MissingPathVariableException.class)
    @ResponseBody
    public Response<?> handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常！", requestURI, e);
        return Response.error("请求参数异常！请求路径中缺少必需的路径变量[%s]。" + e.getVariableName());
    }
}