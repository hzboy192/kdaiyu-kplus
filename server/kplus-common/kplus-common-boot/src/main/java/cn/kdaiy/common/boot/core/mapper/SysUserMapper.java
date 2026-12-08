package cn.kdaiy.common.boot.core.mapper;

import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

import static cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef.SYS_USER_ENTITY;

/**
 * 用户信息表 映射层。
 *
 * @author hzboy192
 * @since v1
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserEntity> {

    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUserEntity 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUserEntity> selectUserList(SysUserEntity sysUserEntity);

    /**
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUserEntity> selectAllocatedList(SysUserEntity user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUserEntity> selectUnallocatedList(SysUserEntity user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public SysUserEntity selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public SysUserEntity selectUserById(Long userId);

    /**
     * 修改用户头像
     *
     * @param userId 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    default int updateUserAvatar(@Param("userId") Long userId, @Param("avatar") String avatar) {
        SysUserEntity user = new SysUserEntity();
        user.setUserId(userId);
        user.setAvatar(avatar);
        return this.update(user);
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    default boolean checkUserNameUnique(String userName, Long userId) {
        return this.selectCountByCondition(SYS_USER_ENTITY.USER_NAME.eq(userName).and(SYS_USER_ENTITY.USER_ID.ne(userId))) < 1;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    default boolean checkPhoneUnique(String phonenumber, Long userId) {
        return this.selectCountByCondition(SYS_USER_ENTITY.PHONENUMBER.eq(phonenumber).and(SYS_USER_ENTITY.USER_ID.ne(userId))) < 1;
    }

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    default boolean checkEmailUnique(String email, Long userId) {
        return this.selectCountByCondition(SYS_USER_ENTITY.EMAIL.eq(email).and(SYS_USER_ENTITY.USER_ID.ne(userId))) < 1;
    }

    /**
     * 校验身份证号是否唯一
     */
    default boolean checkIdCardUnique(String idCard, Long userId) {
        return this.selectCountByCondition(SYS_USER_ENTITY.ID_CARD.eq(idCard).and(SYS_USER_ENTITY.USER_ID.ne(userId))) < 1;
    }
}
