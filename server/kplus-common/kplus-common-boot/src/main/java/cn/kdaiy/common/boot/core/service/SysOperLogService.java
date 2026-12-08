package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysOperLogEntity;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;

import java.util.Date;
import java.util.List;

/**
 * 操作日志记录 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysOperLogService extends IService<SysOperLogEntity> {

    Page<SysOperLogEntity> selectListByPage(Page<SysOperLogEntity> page, SysOperLogEntity operLog);

    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    public List<SysOperLogEntity> selectOperLogList(SysOperLogEntity operLog);


    /**
     * 清空操作日志
     */
    public void cleanOperLog();

    default void insertOperlog(SysOperLogEntity operLog) {
        operLog.setOperTime(new Date());
        this.save(operLog);
    }
}