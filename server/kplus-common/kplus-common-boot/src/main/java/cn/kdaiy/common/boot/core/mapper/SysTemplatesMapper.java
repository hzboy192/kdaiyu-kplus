package cn.kdaiy.common.boot.core.mapper;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import cn.kdaiy.common.boot.core.entity.table.SysTemplatesEntityTableDef;
import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.query.QueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import static cn.kdaiy.common.boot.core.entity.table.SysTemplatesEntityTableDef.SYS_TEMPLATES_ENTITY;

/**
 * 模板数据 映射层。
 *
 * @author hzboy192
 * @since v1
 */
@Mapper
public interface SysTemplatesMapper extends BaseMapper<SysTemplatesEntity> {

    SysTemplatesEntityTableDef t = SYS_TEMPLATES_ENTITY.as("t");

    default QueryWrapper query() {
        return QueryWrapper.create().from(t);
    }

    default SysTemplatesEntity getOneByKey(String tplKey) {
        QueryWrapper queryWrapper = query().select(t.ALL_COLUMNS)
                .where(t.TPL_KEY.eq(tplKey)).and(t.ENABLED.eq(Constants.ENABLE_Y));
        return this.selectOneByQuery(queryWrapper);
    }
}
