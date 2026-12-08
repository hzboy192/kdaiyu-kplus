package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysRoleEntity;
import cn.kdaiy.common.boot.core.entity.SysUserRoleEntity;
import cn.kdaiy.common.boot.core.mapper.SysUserRoleMapper;
import cn.kdaiy.common.boot.core.service.SysRoleService;
import cn.kdaiy.common.boot.core.service.SysUserRoleService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Set;

import static cn.kdaiy.common.boot.core.entity.table.SysUserRoleEntityTableDef.SYS_USER_ROLE_ENTITY;

/**
 * 用户和角色关联表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRoleEntity> implements SysUserRoleService {

    @Resource
    private SysRoleService roleService;

    @Resource
    private RedisCache redisCache;

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_USER_ROLE_ENTITY);
    }

    @Override
    public boolean addRole(Long userId, Long roleId) {
        SysUserRoleEntity entity = new SysUserRoleEntity();
        entity.setUserId(userId);
        entity.setRoleId(roleId);
        return save(entity);
    }

    @Override
    public boolean addDefaultRole(Long userId) {
        String defaultRole = redisCache.get(CacheConstants.SYS_CONFIG_KEY + "sys.user.registerRole");
        if (defaultRole == null) {
            return false;
        }
        SysRoleEntity role = roleService.selectRoleByKey(defaultRole);
        if (role != null) {
            return addRole(userId, role.getRoleId());
        }
        return false;
    }

    @Override
    public boolean setUserRoles(Long userId, Long... roleIds) {
        deleteUserRoleByUserId(userId);
        for (Long roleId : roleIds) {
            addRole(userId, roleId);
        }
        return true;
    }

    @Override
    public boolean setUserRoles(Long userId, String... roleKeys) {
        Set<Long> roleIdSet = new HashSet<>();
        for (String roleKey : roleKeys) {
            SysRoleEntity role = roleService.selectRoleByKey(roleKey);
            roleIdSet.add(role.getRoleId());
        }

        if (roleIdSet.isEmpty()) {
            throw new BizException(StringUtils.format("角色{}不存在!", StringUtils.join(roleKeys)));
        }
        Long[] roleIds = roleIdSet.toArray(new Long[0]);
        return setUserRoles(userId, roleIds);
    }

    @Override
    public boolean deleteUserRoleByUserId(Long userId) {
        return this.remove(query().where(SYS_USER_ROLE_ENTITY.USER_ID.eq(userId)));
    }
}