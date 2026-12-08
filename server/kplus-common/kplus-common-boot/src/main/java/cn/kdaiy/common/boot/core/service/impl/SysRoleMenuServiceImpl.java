package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.boot.core.entity.SysRoleMenuEntity;
import cn.kdaiy.common.boot.core.mapper.SysRoleMenuMapper;
import cn.kdaiy.common.boot.core.service.SysRoleMenuService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import static cn.kdaiy.common.boot.core.entity.table.SysRoleMenuEntityTableDef.SYS_ROLE_MENU_ENTITY;

/**
 * 角色和菜单关联表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysRoleMenuServiceImpl extends ServiceImpl<SysRoleMenuMapper, SysRoleMenuEntity> implements SysRoleMenuService {

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_ROLE_MENU_ENTITY);
    }
}