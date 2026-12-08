package cn.kdaiy.qrtz.mapper;

import cn.kdaiy.qrtz.domain.SysJobLog;
import cn.kdaiy.qrtz.domain.table.SysJobLogTableDef;
import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.row.Db;

import java.util.List;

import static cn.kdaiy.qrtz.domain.table.SysJobLogTableDef.SYS_JOB_LOG;

/**
 * 调度任务日志信息 数据层
 * 
 * 
 */
public interface SysJobLogMapper extends BaseMapper<SysJobLog>
{
    SysJobLogTableDef t = SYS_JOB_LOG.as("t");
    /**
     * 获取quartz调度器日志的计划任务
     * 
     * @param jobLog 调度日志信息
     * @return 调度任务日志集合
     */
    public List<SysJobLog> selectJobLogList(SysJobLog jobLog);

    /**
     * 查询所有调度任务日志
     *
     * @return 调度任务日志列表
     */
    public List<SysJobLog> selectJobLogAll();

    /**
     * 通过调度任务日志ID查询调度信息
     * 
     * @param jobLogId 调度任务日志ID
     * @return 调度任务日志对象信息
     */
    public SysJobLog selectJobLogById(Long jobLogId);

    /**
     * 新增任务日志
     * 
     * @param jobLog 调度日志信息
     * @return 结果
     */
    public int insertJobLog(SysJobLog jobLog);

    /**
     * 批量删除调度日志信息
     * 
     * @param logIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteJobLogByIds(Long[] logIds);

    /**
     * 删除任务日志
     * 
     * @param jobId 调度日志ID
     * @return 结果
     */
    public int deleteJobLogById(Long jobId);

    /**
     * 清空任务日志
     */
    default void cleanJobLog() {
        Db.deleteBySql("truncate table " + SYS_JOB_LOG.getTableName());
    }
}
