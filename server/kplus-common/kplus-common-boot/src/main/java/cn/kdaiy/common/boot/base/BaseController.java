package cn.kdaiy.common.boot.base;

import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.utils.ServletUtils;
import com.mybatisflex.core.paginate.Page;

/**
 * Controller基类，提供通用操作方法
 *
 * @author: Francis
 * @date: 2025/1/18 22:47:00
 * @version: v1.0
 */
public class BaseController {
    
    protected <T> Response<?> success(T data) {
        return Response.success(data);
    }
    
    protected <T> Response<?> success(T data, String message) {
        return Response.success(data, message);
    }
    
    protected Response<?> success() {
        return Response.success();
    }
    
    protected Response<?> error(String message) {
        return Response.error(message);
    }
    
    protected Response<?> bizError(String message) {
        return Response.bizError(message);
    }
    
    protected Response<?> toAjax(int flag) {
        return Response.toAjax(flag);
    }

    protected Response<?> toAjax(boolean flag) {
        return flag ? Response.success() : Response.error();
    }

    protected Response<?> warn(String message) {
        return Response.warn(message);
    }
    
    protected <T> Page<T> getPage(){
        Integer pageNumber = ServletUtils.getParameterToInt("pageNum", 1);
        Integer pageSize = ServletUtils.getParameterToInt("pageSize", 10);
        return Page.of(pageNumber, pageSize);
    }
}
