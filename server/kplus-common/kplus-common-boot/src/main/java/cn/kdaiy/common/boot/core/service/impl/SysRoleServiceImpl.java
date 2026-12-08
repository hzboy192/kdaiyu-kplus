package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.UserConstants;
import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.annotation.DataScope;
import cn.kdaiy.common.boot.core.entity.SysRoleDeptEntity;
import cn.kdaiy.common.boot.core.entity.SysRoleEntity;
import cn.kdaiy.common.boot.core.entity.SysRoleMenuEntity;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.entity.SysUserRoleEntity;
import cn.kdaiy.common.boot.core.entity.table.SysDeptEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysRoleEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserRoleEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysRoleDeptMapper;
import cn.kdaiy.common.boot.core.mapper.SysRoleMapper;
import cn.kdaiy.common.boot.core.mapper.SysRoleMenuMapper;
import cn.kdaiy.common.boot.core.mapper.SysUserRoleMapper;
import cn.kdaiy.common.boot.core.service.SysRoleService;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import cn.kdaiy.common.boot.utils.SpringUtils;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.mybatisflex.core.query.QueryMethods.distinct;
import static com.mybatisflex.core.query.QueryMethods.number;

/**
 * 角色信息表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRoleEntity> implements SysRoleService {
    private final SysUserEntityTableDef u = new SysUserEntityTableDef().as("u");
    private final SysRoleEntityTableDef r = new SysRoleEntityTableDef().as("r");
    private final SysUserRoleEntityTableDef ur = new SysUserRoleEntityTableDef().as("ur");
    private final SysDeptEntityTableDef d = new SysDeptEntityTableDef().as("d");

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Resource
    private SysRoleDeptMapper roleDeptMapper;
    
    @Override
    public QueryWrapper query() {
        return super.query().from(r);
    }

    @Override
    @DataScope(deptAlias = "d")
    public List<SysRoleEntity> selectRoleList(SysRoleEntity role)
    {
        // ${params.dataScope}
        // order by r.role_sort
        QueryWrapper queryWrapper = query().select(
                        distinct(r.ROLE_ID, r.ROLE_NAME, r.ROLE_KEY, r.ROLE_SORT, r.DATA_SCOPE, r.MENU_CHECK_STRICTLY,
                                r.DEPT_CHECK_STRICTLY, r.STATUS, r.DEL_FLAG, r.CREATE_TIME, r.REMARK))
                .leftJoin(ur).on(ur.ROLE_ID.eq(r.ROLE_ID))
                .leftJoin(u).on(u.USER_ID.eq(ur.USER_ID))
                .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
                .where(number(1).eq(1).and(role.getDataScopeSql()).when(StringUtils.isNotEmpty(role.getDataScope())))
                .orderBy(r.ROLE_SORT.asc());
        return this.list(queryWrapper);
    }
    
    @Override
    public Set<String> selectRolePermissionStrByUserId(Long userId) {
        List<SysRoleEntity> perms = selectRolePermissionByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRoleEntity perm : perms)
        {
            if (StringUtils.isNotNull(perm))
            {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }


    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRoleEntity> selectRolesByUserId(Long userId)
    {
        List<SysRoleEntity> userRoles = selectRolePermissionByUserId(userId);
        List<SysRoleEntity> roles = selectRoleAll();
        for (SysRoleEntity role : roles)
        {
            for (SysRoleEntity userRole : userRoles)
            {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue())
                {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }
    
    @Override
    public List<SysRoleEntity> selectRolePermissionByUserId(Long userId) {
        // select distinct r.role_id, r.role_name, r.role_key, r.role_sort, r.data_scope, r.menu_check_strictly, r.dept_check_strictly,
        //         r.status, r.del_flag, r.create_time, r.remark
        // from sys_role r
        // left join sys_user_role ur on ur.role_id = r.role_id
        // left join sys_user u on u.user_id = ur.user_id
        // left join sys_dept d on u.dept_id = d.dept_id
        // WHERE r.del_flag = '0' and ur.user_id = #{userId}
        
        QueryWrapper queryWrapper = query().select(
            distinct(r.ROLE_ID, r.ROLE_NAME, r.ROLE_KEY, r.ROLE_SORT, r.DATA_SCOPE, r.MENU_CHECK_STRICTLY, 
                r.DEPT_CHECK_STRICTLY, r.STATUS, r.DEL_FLAG, r.CREATE_TIME, r.REMARK))
            .leftJoin(ur).on(ur.ROLE_ID.eq(r.ROLE_ID))
            .leftJoin(u).on(u.USER_ID.eq(ur.USER_ID))
            .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
        .where(r.DEL_FLAG.eq('0')).and(ur.USER_ID.eq(userId));
        return list(queryWrapper);
    }

    @Override
    public SysRoleEntity selectRoleByKey(String roleKey) {
        QueryWrapper queryWrapper = query().select(r.ALL_COLUMNS).where(r.ROLE_KEY.eq(roleKey));
        return this.getOne(queryWrapper);
    }


    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    @Override
    public List<SysRoleEntity> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new SysRoleEntity());
    }

    /**
     * 根据用户ID获取角色选择框列表
     *
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return mapper.selectRoleListByUserId(userId);
    }

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    @Override
    public SysRoleEntity selectRoleById(Long roleId) {
        return mapper.selectRoleById(roleId);
    }

    /**
     * 校验角色名称是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleNameUnique(SysRoleEntity role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRoleEntity info = mapper.checkRoleNameUnique(role.getRoleName());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验角色权限是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleKeyUnique(SysRoleEntity role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRoleEntity info = mapper.checkRoleKeyUnique(role.getRoleKey());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验角色是否允许操作
     *
     * @param role 角色信息
     */
    @Override
    public void checkRoleAllowed(SysRoleEntity role) {
        if (StringUtils.isNotNull(role.getRoleId()) && role.isAdmin()) {
            throw new BizException("不允许操作超级管理员角色");
        }
    }

    /**
     * 校验角色是否有数据权限
     *
     * @param roleIds 角色id
     */
    @Override
    public void checkRoleDataScope(Long... roleIds) {
        if (!SysUserEntity.isAdmin(SecurityUtils.getUserId())) {
            for (Long roleId : roleIds) {
                SysRoleEntity role = new SysRoleEntity();
                role.setRoleId(roleId);
                List<SysRoleEntity> roles = SpringUtils.getAopProxy(this).selectRoleList(role);
                if (StringUtils.isEmpty(roles)) {
                    throw new BizException("没有权限访问角色数据！");
                }
            }
        }
    }

    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    public int countUserRoleByRoleId(Long roleId) {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertRole(SysRoleEntity role) {
        // 新增角色信息
        mapper.insertRole(role);
        return insertRoleMenu(role);
    }

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateRole(SysRoleEntity role) {
        // 修改角色信息
        mapper.updateRole(role);
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(role.getRoleId());
        return insertRoleMenu(role);
    }

    /**
     * 修改角色状态
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public int updateRoleStatus(SysRoleEntity role) {
        return mapper.updateRole(role);
    }

    /**
     * 修改数据权限信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int authDataScope(SysRoleEntity role) {
        // 修改角色信息
        mapper.updateRole(role);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        // 新增角色和部门信息（数据权限）
        return insertRoleDept(role);
    }

    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    public int insertRoleMenu(SysRoleEntity role) {
        int rows = 1;
        // 新增用户与角色管理
        List<SysRoleMenuEntity> list = new ArrayList<SysRoleMenuEntity>();
        for (Long menuId : role.getMenuIds()) {
            SysRoleMenuEntity rm = new SysRoleMenuEntity();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (list.size() > 0) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    /**
     * 新增角色部门信息(数据权限)
     *
     * @param role 角色对象
     */
    public int insertRoleDept(SysRoleEntity role) {
        int rows = 1;
        // 新增角色与部门（数据权限）管理
        List<SysRoleDeptEntity> list = new ArrayList<SysRoleDeptEntity>();
        for (Long deptId : role.getDeptIds()) {
            SysRoleDeptEntity rd = new SysRoleDeptEntity();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (list.size() > 0) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleById(Long roleId) {
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        return mapper.deleteRoleById(roleId);
    }

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRoleEntity(roleId));
            checkRoleDataScope(roleId);
            SysRoleEntity role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new BizException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDept(roleIds);
        return mapper.deleteRoleByIds(roleIds);
    }

    /**
     * 取消授权用户角色
     *
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    @Override
    public int deleteAuthUser(SysUserRoleEntity userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    /**
     * 批量取消授权用户角色
     *
     * @param roleId 角色ID
     * @param userIds 需要取消授权的用户数据ID
     * @return 结果
     */
    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    /**
     * 批量选择授权用户角色
     *
     * @param roleId 角色ID
     * @param userIds 需要授权的用户数据ID
     * @return 结果
     */
    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        // 新增用户与角色管理
        List<SysUserRoleEntity> list = new ArrayList<SysUserRoleEntity>();
        for (Long userId : userIds) {
            SysUserRoleEntity ur = new SysUserRoleEntity();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }
}