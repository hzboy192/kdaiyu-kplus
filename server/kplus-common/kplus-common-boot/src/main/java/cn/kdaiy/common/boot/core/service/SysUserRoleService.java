package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.boot.core.entity.SysUserRoleEntity;
import com.mybatisflex.core.service.IService;

/**
 * 用户和角色关联表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysUserRoleService extends IService<SysUserRoleEntity> {

    /**
     * 给用户添加默认角色
     */
    boolean addRole(Long userId, Long roleId);

    boolean addDefaultRole(Long userId);

    boolean setUserRoles(Long userId, Long... roleId);

    boolean setUserRoles(Long userId, String... roleKey);

    boolean deleteUserRoleByUserId(Long userId);
}