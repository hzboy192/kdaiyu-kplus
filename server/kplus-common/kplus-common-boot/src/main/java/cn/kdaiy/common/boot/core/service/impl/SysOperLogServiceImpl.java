package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.boot.core.entity.SysOperLogEntity;
import cn.kdaiy.common.boot.core.entity.table.SysOperLogEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysOperLogMapper;
import cn.kdaiy.common.boot.core.service.SysOperLogService;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysOperLogEntityTableDef.SYS_OPER_LOG_ENTITY;

/**
 * 操作日志记录 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLogEntity> implements SysOperLogService {

    private final SqlOperators sqlOperators = SqlOperators.of(SysOperLogEntity::getOperIp, SqlOperator.LIKE)
            .set(SysOperLogEntity::getTitle, SqlOperator.LIKE)
            .set(SysOperLogEntity::getOperName, SqlOperator.LIKE);

    private final SysOperLogEntityTableDef t = SYS_OPER_LOG_ENTITY;

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_OPER_LOG_ENTITY);
    }

    @Override
    public Page<SysOperLogEntity> selectListByPage(Page<SysOperLogEntity> page, SysOperLogEntity operLog) {
        QueryWrapper queryWrapper = QueryWrapper.create(operLog, sqlOperators).from(SysOperLogEntity.class);

        queryWrapper.where(t.OPER_TIME.ge(DateUtils.parseDate(operLog.getParams().get("beginTime"))))
                .and(t.OPER_TIME.le(DateUtils.parseDate(operLog.getParams().get("endTime"))))
                .orderBy(t.OPER_ID.desc());

        return this.page(page, queryWrapper);
    }
    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    @Override
    public List<SysOperLogEntity> selectOperLogList(SysOperLogEntity operLog) {
        return this.list(QueryWrapper.create(operLog, sqlOperators).from(SysOperLogEntity.class));
    }

    /**
     * 清空操作日志
     */
    @Override
    public void cleanOperLog() {
        mapper.cleanOperLog();
    }
}