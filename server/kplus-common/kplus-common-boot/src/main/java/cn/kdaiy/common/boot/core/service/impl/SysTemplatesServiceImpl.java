package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import cn.kdaiy.common.boot.core.entity.table.SysTemplatesEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysTemplatesMapper;
import cn.kdaiy.common.boot.core.service.SysTemplatesService;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import static cn.kdaiy.common.boot.core.entity.table.SysTemplatesEntityTableDef.SYS_TEMPLATES_ENTITY;


/**
 * 模板数据 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysTemplatesServiceImpl extends ServiceImpl<SysTemplatesMapper, SysTemplatesEntity> implements SysTemplatesService {

    private final static SysTemplatesEntityTableDef t = SYS_TEMPLATES_ENTITY;
    private final SqlOperators sqlOperators = SqlOperators.of(SysTemplatesEntity::getTitle, SqlOperator.LIKE)
            .set(SysTemplatesEntity::getTplKey, SqlOperator.LIKE)
            .set(SysTemplatesEntity::getTplContent, SqlOperator.LIKE);

    @Resource
    private VelocityEngine velocityEngine;

    @Override
    public Page<SysTemplatesEntity> selectListByPage(Page<SysTemplatesEntity> page, SysTemplatesEntity entity) {
        QueryWrapper query = QueryWrapper.create(entity, sqlOperators).from(SysTemplatesEntity.class);
        query.where(t.UPDATE_TIME.ge(DateUtils.parseDate(entity.getParams().get("beginTime"))))
                .and(t.UPDATE_TIME.le(DateUtils.parseDate(entity.getParams().get("endTime"))))
                .orderBy(t.ID.asc());
        return this.page(page, query);
    }

    @Override
    public List<SysTemplatesEntity> selectList(SysTemplatesEntity entity) {
        QueryWrapper query = QueryWrapper.create(entity, sqlOperators).from(SysTemplatesEntity.class);
        return this.list(query);
    }
    
    @Override
    public SysTemplatesEntity getOneByKey(String tplKey) {
        return this.mapper.getOneByKey(tplKey);
    }

    @Override
    public String renderTemplate(String template, Map<String, Object> params) {
        VelocityContext context = new VelocityContext();
        if (params != null){
            params.entrySet().stream().iterator().forEachRemaining(ent ->{
                context.put(ent.getKey(), ent.getValue());
            });
        }
        StringWriter writer = new StringWriter();
        boolean res = velocityEngine.evaluate(context, writer, "template", template);
        if (!res){
            throw new BizException("模板解析失败!");
        }
        return writer.toString();
    }


    @Override
    public String renderTemplateByKey(String tplKey, Map<String, Object> params) {
        VelocityContext context = new VelocityContext();
        if (params != null) {
            params.entrySet().stream().iterator().forEachRemaining(ent -> {
                context.put(ent.getKey(), ent.getValue());
            });
        }
        SysTemplatesEntity template = getOneByKey(tplKey);
        return renderTemplate(template.getTplContent(), params);
    }


    @Override
    public SysTemplatesEntity renderByKey(String tplKey, Map<String, Object> params) {
        VelocityContext context = new VelocityContext();
        if (params != null) {
            params.entrySet().stream().iterator().forEachRemaining(ent -> {
                context.put(ent.getKey(), ent.getValue());
            });
        }
        SysTemplatesEntity template = getOneByKey(tplKey);
        if (template == null) {
            throw new BizException(StringUtils.format("模板不存在!模板Key[{}]", tplKey));
        }
        String content = renderTemplate(template.getTplContent(), params);
        template.setRenderContent(content);
        return template;
    }

}