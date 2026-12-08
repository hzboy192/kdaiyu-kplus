package cn.kdaiy.common.boot.core.service;


import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.ChangePasswdBody;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 用户信息表 服务层。
 *
 * @author hzboy192
 * @since v1
 */
public interface SysUserService extends IService<SysUserEntity> {


    Page<SysUserEntity> selectListByPage(Page<SysUserEntity> page, SysUserEntity user);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户实体
     */
    SysUserEntity getUserByUsername(String username);

    /**
     * 修改用户密码
     *
     * @param passwdBody 修改密码实体
     * @return boolean
     */
    boolean changePassword(ChangePasswdBody passwdBody);

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUserEntity> selectUserList(SysUserEntity user);

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public Page<SysUserEntity> selectAllocatedList(SysUserEntity user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public Page<SysUserEntity> selectUnallocatedList(SysUserEntity user);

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
     * 根据用户ID查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserRoleGroup(String userName);

    /**
     * 根据用户ID查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserPostGroup(String userName);

    /**
     * 根据手机号查询用户是否存在
     *
     * @param user 用户信息
     * @return boolean
     */
    boolean checkUserNameUnique(SysUserEntity user);

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean checkPhoneUnique(SysUserEntity user);

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean checkEmailUnique(SysUserEntity user);

    /**
     * 校验身份证号是否唯一
     */
    boolean checkIdCardUnique(SysUserEntity user);

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    public void checkUserAllowed(SysUserEntity user);

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    public void checkUserDataScope(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUserEntity user);

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean registerUser(SysUserEntity user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUserEntity user);

    /**
     * 用户授权角色
     *
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserStatus(SysUserEntity user);

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserProfile(SysUserEntity user);

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    public boolean updateUserAvatar(Long userId, String avatar);

    /**
     * 重置用户密码
     *
     * @param userName 用户 名
     * @return 结果
     */
    public boolean resetUserPwd(String userName, String password);

    /**
     * 重置用户密码
     *
     * @param userId 用户ID
     * @param password 密码
     * @return 结果
     */
    public boolean resetUserPwd(Long userId, String password);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(Long[] userIds);

    /**
     * 导入用户数据
     *
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importUser(List<SysUserEntity> userList, Boolean isUpdateSupport, String operName);

    /**
     * 获取验证码key
     *
     * @param username 用户名
     * @param uuid uuid
     * @return key
     */
    default String getVerifyKey(String username, String uuid) {
        if (StringUtils.isEmail(username)) {
            return CacheConstants.CAPTCHA_TYPE_EMAIL + username;
        } else if (StringUtils.isPhoneNumber(username)) {
            return CacheConstants.CAPTCHA_TYPE_PHONE + username;
        }
        return CacheConstants.CAPTCHA_CODE_KEY + uuid;
    }

    /**
     * 校验验证码
     *
     * @param username 用户名
     * @param uuid uuid
     * @param code 验证码
     */
    String validateCaptcha(String username, String uuid, String code);


    /**
     * 删除验证码
     *
     * @param username 用户名
     * @param uuid uuid
     */
    void removeCaptcha(String username, String uuid);


    void removeCaptcha(String key);
}