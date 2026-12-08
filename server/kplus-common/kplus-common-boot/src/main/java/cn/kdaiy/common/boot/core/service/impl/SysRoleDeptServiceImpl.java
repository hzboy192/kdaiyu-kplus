package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.boot.core.entity.SysRoleDeptEntity;
import cn.kdaiy.common.boot.core.mapper.SysRoleDeptMapper;
import cn.kdaiy.common.boot.core.service.SysRoleDeptService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import static cn.kdaiy.common.boot.core.entity.table.SysRoleDeptEntityTableDef.SYS_ROLE_DEPT_ENTITY;

/**
 * 角色和部门关联表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysRoleDeptServiceImpl extends ServiceImpl<SysRoleDeptMapper, SysRoleDeptEntity> implements SysRoleDeptService {

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_ROLE_DEPT_ENTITY);
    }
}