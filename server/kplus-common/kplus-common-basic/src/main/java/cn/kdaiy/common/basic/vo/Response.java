package cn.kdaiy.common.basic.vo;

import cn.kdaiy.common.basic.Constants;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class Response<T> {

    private int status;

    private Object data;

    private String message;

    public Response(int status){
        this.status = status;
    }

    public Response(int status, String message){
        this.status = status;
        this.message = message;
    }

    public Response(int status, T data, String message){
        this.status = status;
        this.data = data;
        this.message = message;
    }
    
    /**
     * @param data 响应数据
     * @return Response
     * @author PengHao
     */
    public static <T> Response<T> success(T data){
        return new Response<T>(Constants.HTTP_STATUS_SUCCESS, data, Constants.SUCCESS);
    }

    public static <T> Response<T> success(){
        return new Response<T>(Constants.HTTP_STATUS_SUCCESS, Constants.SUCCESS);
    }

    public static <T> Response<T> toAjax(int flag) {
        if (flag > 0) {
            return new Response<T>(Constants.HTTP_STATUS_SUCCESS, Constants.SUCCESS);
        } else {
            return new Response<T>(Constants.HTTP_STATUS_BIZ_ERROR, Constants.FAILURE);
        }
    }

    /**
     * @param data 响应数据
     * @param message 响应消息
     * @return Response
     * @author PengHao
     */
    public static <T> Response<T> success(T data, String message){
        return new Response<T>(Constants.HTTP_STATUS_SUCCESS, data, message);
    }

    public static <T> Response<T> error() {
        return new Response<>(Constants.HTTP_STATUS_ERROR, Constants.FAILURE);
    }

    /**
     * @param message 响应消息
     * @return Response
     * @author PengHao
     */
    public static Response<?> error(String message){
        return new Response<>(Constants.HTTP_STATUS_ERROR, Constants.SERVER_ERROR, message);
    }


    /**
     * @param message 响应消息
     * @return Response
     * @author PengHao
     */
    public static Response<?> bizError(String message) {
        return bizError(Constants.HTTP_STATUS_BIZ_ERROR, Constants.BIZ_EXCEPTION, message);
    }

    public static <T> Response<?> bizError(int status, T data, String message) {
        return new Response<T>(status, data, message);
    }

    public static <T> Response<?> bizError(T data, String message) {
        return bizError(Constants.HTTP_STATUS_BIZ_ERROR, data, message);
    }

    public static <T> Response<?> warn(T data, String msg) {
        return new Response<>(Constants.HTTP_STATUS_WARN, data, msg);
    }

    public static <T> Response<?> warn(String msg) {
        return new Response<>(Constants.HTTP_STATUS_WARN, msg);
    }
    /**
     * @param data 响应数据
     * @return Response
     * @author PengHao
     */
    public static <T> Response<T> authenticationFailed(T data){
        return authenticationFailed(data, "Authentication failed!");
    }

    /**
     * @param data, message
     * @return Response
     * @author PengHao
     */
    public static <T> Response<T> authenticationFailed(T data, String message){
        return new Response<T>(Constants.HTTP_STATUS_NOT_AUTH_FAILED, data, message);
    }

    /**
     * 回资源找不到异常
     * @param data
     * @return Response
     * @author PengHao
     */
    public static <T> Response<T> notFound(T data) {
        return new Response<T>(Constants.HTTP_STATUS_NOT_FOUND, data, "Resource not found, Please check url.");
    }

    public void put(String key, Object value){
        if (data == null){
            data = new HashMap<String, Object>();
        }
        ((Map<String, Object>)data).put(key, value);
    }
    

    public void setData(T data) {
        this.data = data;
    }

    public T getData() {
        return (T)data;
    }

}
