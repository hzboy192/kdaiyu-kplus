package cn.kdaiy.common.boot.core.mapper;

import cn.kdaiy.common.boot.core.entity.SysLogininforEntity;
import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.row.Db;
import org.apache.ibatis.annotations.Mapper;

import static cn.kdaiy.common.boot.core.entity.table.SysLogininforEntityTableDef.SYS_LOGININFOR_ENTITY;

/**
 * 系统访问记录 映射层。
 *
 * @author hzboy192
 * @since v1
 */
@Mapper
public interface SysLogininforMapper extends BaseMapper<SysLogininforEntity> {

    /**
     * 清空系统登录日志
     *
     * @return 结果
     */
    default int cleanLogininfor() {
        return Db.deleteBySql("truncate table " + SYS_LOGININFOR_ENTITY.getTableName());
    }
}
