package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysLogininforEntity;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 系统访问记录 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysLogininforService extends IService<SysLogininforEntity> {

    Page<SysLogininforEntity> selectListByPage(Page<SysLogininforEntity> page, SysLogininforEntity logininfor);
    /**
     * 新增系统登录日志
     *
     * @param logininfor 访问日志对象
     */
    public void insertLogininfor(SysLogininforEntity logininfor);

    /**
     * 查询系统登录日志集合
     *
     * @param logininfor 访问日志对象
     * @return 登录记录集合
     */
    public List<SysLogininforEntity> selectLogininforList(SysLogininforEntity logininfor);

    /**
     * 批量删除系统登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     * @return 结果
     */
    public int deleteLogininforByIds(Long[] infoIds);

    /**
     * 清空系统登录日志
     */
    public void cleanLogininfor();
}