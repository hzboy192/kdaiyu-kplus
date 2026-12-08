package cn.kdaiy.common.boot.core.mapper;

import cn.kdaiy.common.boot.core.entity.SysOperLogEntity;
import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.row.Db;
import org.apache.ibatis.annotations.Mapper;

import static cn.kdaiy.common.boot.core.entity.table.SysOperLogEntityTableDef.SYS_OPER_LOG_ENTITY;

/**
 * 操作日志记录 映射层。
 *
 * @author hzboy192
 * @since v1
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLogEntity> {

    /**
     * 清空操作日志
     */
    default void cleanOperLog() {
        Db.deleteBySql("truncate table " + SYS_OPER_LOG_ENTITY.getTableName());
    }

}
