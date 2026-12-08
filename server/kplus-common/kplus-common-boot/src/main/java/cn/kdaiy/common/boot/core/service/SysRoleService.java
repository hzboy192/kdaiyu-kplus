package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.boot.core.entity.SysRoleEntity;
import cn.kdaiy.common.boot.core.entity.SysUserRoleEntity;
import cn.kdaiy.common.boot.core.entity.table.SysRoleEntityTableDef;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.core.service.IService;

import java.util.List;
import java.util.Set;

/**
 * 角色信息表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysRoleService extends IService<SysRoleEntity> {

    SysRoleEntityTableDef r = new SysRoleEntityTableDef();

    String ROLE_FREE = "ROLE_FREE";

    String ROLE_ADMIN = "ROLE_ADMIN";

    String ROLE_USER = "ROLE_USER";

    String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";

    String ROLE_VIP = "ROLE_VIP";

    String ROLE_SVIP = "ROLE_SVIP";

    default Page<SysRoleEntity> selectListByPage(Page<SysRoleEntity> page, SysRoleEntity role) {

        SqlOperators sqlOperators = SqlOperators.of(SysRoleEntity::getRoleName, SqlOperator.LIKE)
                .set(SysRoleEntity::getRoleKey, SqlOperator.LIKE);

        QueryWrapper queryWrapper = QueryWrapper.create(role, sqlOperators).from(SysRoleEntity.class);
        queryWrapper.and(r.CREATE_TIME.ge(DateUtils.parseDate(role.getParams().get("beginTime"))))
                .and(r.CREATE_TIME.le(DateUtils.parseDate(role.getParams().get("endTime"))));
        queryWrapper.orderBy(r.ROLE_SORT.asc());
        return this.page(page, queryWrapper);
    }


    Set<String> selectRolePermissionStrByUserId(Long userId);


    SysRoleEntity selectRoleByKey(String roleKey);

    /**
     * 根据条件分页查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    public List<SysRoleEntity> selectRoleList(SysRoleEntity role);

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<SysRoleEntity> selectRolesByUserId(Long userId);

    /**
     * 根据用户ID查询角色权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    public List<SysRoleEntity> selectRolePermissionByUserId(Long userId);

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    public List<SysRoleEntity> selectRoleAll();

    /**
     * 根据用户ID获取角色选择框列表
     *
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    public List<Long> selectRoleListByUserId(Long userId);

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    public SysRoleEntity selectRoleById(Long roleId);

    /**
     * 校验角色名称是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    public boolean checkRoleNameUnique(SysRoleEntity role);

    /**
     * 校验角色权限是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    public boolean checkRoleKeyUnique(SysRoleEntity role);

    /**
     * 校验角色是否允许操作
     *
     * @param role 角色信息
     */
    public void checkRoleAllowed(SysRoleEntity role);

    /**
     * 校验角色是否有数据权限
     *
     * @param roleIds 角色id
     */
    public void checkRoleDataScope(Long... roleIds);

    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色ID
     * @return 结果
     */
    public int countUserRoleByRoleId(Long roleId);

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    public int insertRole(SysRoleEntity role);

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    public int updateRole(SysRoleEntity role);

    /**
     * 修改角色状态
     *
     * @param role 角色信息
     * @return 结果
     */
    public int updateRoleStatus(SysRoleEntity role);

    /**
     * 修改数据权限信息
     *
     * @param role 角色信息
     * @return 结果
     */
    public int authDataScope(SysRoleEntity role);

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    public int deleteRoleById(Long roleId);

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    public int deleteRoleByIds(Long[] roleIds);

    /**
     * 取消授权用户角色
     *
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    public int deleteAuthUser(SysUserRoleEntity userRole);

    /**
     * 批量取消授权用户角色
     *
     * @param roleId 角色ID
     * @param userIds 需要取消授权的用户数据ID
     * @return 结果
     */
    public int deleteAuthUsers(Long roleId, Long[] userIds);

    /**
     * 批量选择授权用户角色
     *
     * @param roleId 角色ID
     * @param userIds 需要删除的用户数据ID
     * @return 结果
     */
    public int insertAuthUsers(Long roleId, Long[] userIds);
}