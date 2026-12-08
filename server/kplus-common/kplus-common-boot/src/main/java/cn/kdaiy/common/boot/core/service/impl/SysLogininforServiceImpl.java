package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.boot.core.entity.SysLogininforEntity;
import cn.kdaiy.common.boot.core.entity.table.SysLogininforEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysLogininforMapper;
import cn.kdaiy.common.boot.core.service.SysLogininforService;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysLogininforEntityTableDef.SYS_LOGININFOR_ENTITY;

/**
 * 系统访问记录 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysLogininforServiceImpl extends ServiceImpl<SysLogininforMapper, SysLogininforEntity> implements SysLogininforService {

    private final SqlOperators sqlOperators = SqlOperators.of(SysLogininforEntity::getIpaddr, SqlOperator.LIKE)
            .set(SysLogininforEntity::getUserName, SqlOperator.LIKE);

    private final SysLogininforEntityTableDef t = SYS_LOGININFOR_ENTITY;

    @Override
    public QueryWrapper query() {
        return super.query().from(t);
    }

    @Override
    public Page<SysLogininforEntity> selectListByPage(Page<SysLogininforEntity> page, SysLogininforEntity logininfor) {
        QueryWrapper queryWrapper = QueryWrapper.create(logininfor, sqlOperators).from(SysLogininforEntity.class);
        queryWrapper.where(t.LOGIN_TIME.ge(DateUtils.parseDate(logininfor.getParams().get("beginTime"))))
                .and(t.LOGIN_TIME.le(DateUtils.parseDate(logininfor.getParams().get("endTime"))))
                .orderBy(t.INFO_ID.desc());

        return this.page(page, queryWrapper);
    }

    /**
     * 新增系统登录日志
     *
     * @param logininfor 访问日志对象
     */
    @Override
    public void insertLogininfor(SysLogininforEntity logininfor) {
        mapper.insert(logininfor, true);
    }

    /**
     * 查询系统登录日志集合
     *
     * @param logininfor 访问日志对象
     * @return 登录记录集合
     */
    @Override
    public List<SysLogininforEntity> selectLogininforList(SysLogininforEntity logininfor) {
        SqlOperators sqlOperators = SqlOperators.of(SysLogininforEntity::getIpaddr, SqlOperator.LIKE)
                .set(SysLogininforEntity::getUserName, SqlOperator.LIKE);
        return mapper.selectListByQuery(QueryWrapper.create(logininfor, sqlOperators).from(SysLogininforEntity.class));
    }

    /**
     * 批量删除系统登录日志
     *
     * @param infoIds 需要删除的登录日志ID
     * @return 结果
     */
    @Override
    public int deleteLogininforByIds(Long[] infoIds) {
        return mapper.deleteBatchByIds(Arrays.asList(infoIds));
    }

    /**
     * 清空系统登录日志
     */
    @Override
    public void cleanLogininfor() {
        mapper.cleanLogininfor();
    }
}