package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 模板数据 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysTemplatesService extends IService<SysTemplatesEntity> {
    /**
     * 查询模板数据 列表
     */
    List<SysTemplatesEntity> selectList(SysTemplatesEntity entity);

    /**
     * 查询模板数据 分页
     */
    Page<SysTemplatesEntity> selectListByPage(Page<SysTemplatesEntity> page, SysTemplatesEntity entity);
    
    SysTemplatesEntity getOneByKey(String tplKey);

    /**
     * 渲染模板
     * @param template 模板字符串
     * @param params 参数
     * @return 渲染后的模板字符串
     */
    String renderTemplate(String template, Map<String, Object> params);

    /**
     *  通过模板key 渲染模板
     * @param tplKey 模板key
     * @param params 参数
     * @return 渲染后的模板字符串
     */
    String renderTemplateByKey(String tplKey, Map<String, Object> params);


    /**
     *  通过模板key 渲染模板
     * @param tplKey 模板key
     * @param params 参数
     * @return SysTemplatesEntity
     */
    SysTemplatesEntity renderByKey(String tplKey, Map<String, Object> params);

}