package cn.kdaiy.common.boot.core.service.impl;


import cn.kdaiy.common.basic.exception.BizException;
import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.boot.annotation.DataScope;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.entity.SysPostEntity;
import cn.kdaiy.common.boot.core.entity.SysRoleEntity;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.entity.SysUserPostEntity;
import cn.kdaiy.common.boot.core.entity.SysUserRoleEntity;
import cn.kdaiy.common.boot.core.entity.table.SysDeptEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysRoleEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef;
import cn.kdaiy.common.boot.core.entity.table.SysUserRoleEntityTableDef;
import cn.kdaiy.common.boot.core.mapper.SysPostMapper;
import cn.kdaiy.common.boot.core.mapper.SysRoleMapper;
import cn.kdaiy.common.boot.core.mapper.SysUserMapper;
import cn.kdaiy.common.boot.core.mapper.SysUserPostMapper;
import cn.kdaiy.common.boot.core.mapper.SysUserRoleMapper;
import cn.kdaiy.common.boot.core.model.ChangePasswdBody;
import cn.kdaiy.common.boot.core.service.SysConfigService;
import cn.kdaiy.common.boot.core.service.SysDeptService;
import cn.kdaiy.common.boot.core.service.SysUserService;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import cn.kdaiy.common.boot.utils.SpringUtils;
import cn.kdaiy.common.boot.utils.bean.BeanValidators;
import com.mybatisflex.core.constant.SqlOperator;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.query.SqlOperators;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static cn.kdaiy.common.boot.core.entity.table.SysUserEntityTableDef.SYS_USER_ENTITY;
import static com.mybatisflex.core.query.QueryMethods.distinct;

/**
 * 用户信息表 服务层实现。
 *
 * @author hzboy192
 * @since v1
 */
@Service
@Slf4j
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUserEntity> implements SysUserService {

    private final SysUserEntityTableDef u = SYS_USER_ENTITY.as("u");
    private final SysRoleEntityTableDef r = new SysRoleEntityTableDef().as("r");
    private final SysUserRoleEntityTableDef ur = new SysUserRoleEntityTableDef().as("ur");
    private final SysDeptEntityTableDef d = new SysDeptEntityTableDef().as("d");

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysPostMapper postMapper;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Resource
    private SysUserPostMapper userPostMapper;

    @Resource
    private SysConfigService configService;

    @Resource
    private SysDeptService deptService;

    @Resource
    protected Validator validator;

    @Resource
    protected RedisCache redisCache;

    @Override
    public QueryWrapper query() {
        return super.query().from(u);
    }

    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public Page<SysUserEntity> selectListByPage(Page<SysUserEntity> page, SysUserEntity user) {
        SqlOperators sqlOperators = SqlOperators.of(SysUserEntity::getUserName, SqlOperator.LIKE)
                .set(SysUserEntity::getPhonenumber, SqlOperator.LIKE);
        QueryWrapper queryWrapper = QueryWrapper.create(user, sqlOperators).select(d.DEPT_NAME).from(u).as("u")
                .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
                .where(u.CREATE_TIME.ge(DateUtils.parseDate(user.getParams().get("beginTime"))))
                .and(u.CREATE_TIME.lt(DateUtils.parseDate(user.getParams().get("endTime"))))
                .and(u.DEPT_ID.eq(user.getDept()))
                .and(StringUtils.defaultIfEmpty(user.getDataScopeSql(), "1=1"))
                .orderBy(SYS_USER_ENTITY.USER_ID.asc());
        // 参考xml配置，递归获取子部门数据咱未实现
        // mapper.selectUserList(user);
        return this.page(page, queryWrapper);
    }

    @Override
    public SysUserEntity getUserByUsername(String username) {
        QueryWrapper queryWrapper = query().select(
                        u.USER_ID, u.DEPT_ID, u.USER_NAME, u.NICK_NAME, u.EMAIL, u.AVATAR, u.PHONENUMBER, u.PASSWORD, u.SEX,
                        u.STATUS, u.DEL_FLAG, u.LOGIN_IP, u.LOGIN_DATE, u.CREATE_BY, u.CREATE_TIME, u.REMARK, d.DEPT_ID, d.PARENT_ID,
                        d.ANCESTORS, d.DEPT_NAME, d.ORDER_NUM, d.LEADER, d.STATUS,
                        r.ROLE_ID, r.ROLE_NAME, r.ROLE_KEY, r.ROLE_SORT, r.DATA_SCOPE, r.STATUS)
                .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
                .leftJoin(ur).on(ur.USER_ID.eq(u.USER_ID))
                .leftJoin(r).on(r.ROLE_ID.eq(ur.ROLE_ID))
                .where(u.USER_NAME.eq(username, StringUtils.hasText(username))
                        .or(u.EMAIL.eq(username))
                        .or(u.PHONENUMBER.eq(username)));
        return this.getOne(queryWrapper);
    }

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<SysUserEntity> selectUserList(SysUserEntity user) {
        return mapper.selectUserList(user);
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public Page<SysUserEntity> selectAllocatedList(SysUserEntity user) {
        QueryWrapper queryWrapper = query()
                .select(distinct(u.USER_ID, u.DEPT_ID, u.USER_NAME, u.NICK_NAME, u.EMAIL, u.PHONENUMBER, u.STATUS, u.CREATE_TIME))
                .from(u).as("u")
                .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
                .leftJoin(ur).on(u.USER_ID.eq(ur.USER_ID))
                .leftJoin(r).on(r.ROLE_ID.eq(ur.ROLE_ID))
                .where(u.DEL_FLAG.eq("0"))
                .and(r.ROLE_ID.eq(user.getRoleId()))
                .and(u.USER_NAME.like(user.getUserName()).when(StringUtils.hasText(user.getUserName())))
                .and(u.PHONENUMBER.like(user.getPhonenumber()).when(StringUtils.hasText(user.getPhonenumber())))
                .and(StringUtils.defaultIfEmpty(user.getDataScopeSql(), "1=1"))
                .orderBy(u.USER_ID.asc());
        return this.page(Page.of(user.getPageNum(), user.getPageSize()), queryWrapper);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public Page<SysUserEntity> selectUnallocatedList(SysUserEntity user) {
        QueryWrapper queryWrapper = query()
                .select(distinct(u.USER_ID, u.DEPT_ID, u.USER_NAME, u.NICK_NAME, u.EMAIL, u.PHONENUMBER, u.STATUS, u.CREATE_TIME))
                .from(u).as("u")
                .leftJoin(d).on(u.DEPT_ID.eq(d.DEPT_ID))
                .leftJoin(ur).on(u.USER_ID.eq(ur.USER_ID))
                .leftJoin(r).on(r.ROLE_ID.eq(ur.ROLE_ID))
                .where(u.DEL_FLAG.eq("0"))
                .and(r.ROLE_ID.ne(user.getRoleId()).or(r.ROLE_ID.isNull()))
                .and(u.USER_ID.notIn(
                        QueryWrapper.create()
                                .select(u.USER_ID)
                                .from(u)
                                .innerJoin(ur).on(u.USER_ID.eq(ur.USER_ID).and(ur.ROLE_ID.eq(user.getRoleId())))
                ))
                .and(u.USER_NAME.like(user.getUserName()).when(StringUtils.hasText(user.getUserName())))
                .and(u.PHONENUMBER.like(user.getPhonenumber()).when(StringUtils.hasText(user.getPhonenumber())))
                .and(StringUtils.defaultIfEmpty(user.getDataScopeSql(), "1=1"))
                .orderBy(u.USER_ID.asc());
        return this.page(Page.of(user.getPageNum(), user.getPageSize()), queryWrapper);
    }


    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Override
    public SysUserEntity selectUserByUserName(String userName) {
        return mapper.selectUserByUserName(userName);
    }

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Override
    public SysUserEntity selectUserById(Long userId) {
        return mapper.selectUserById(userId);
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName) {
        List<SysRoleEntity> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysRoleEntity::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName) {
        List<SysPostEntity> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPostEntity::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(SysUserEntity user) {
        return mapper.checkUserNameUnique(user.getUserName(), user.getUserId());
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 检测结果
     */
    @Override
    public boolean checkPhoneUnique(SysUserEntity user) {
        return mapper.checkPhoneUnique(user.getPhonenumber(), user.getUserId());
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 检测结果
     */
    @Override
    public boolean checkEmailUnique(SysUserEntity user) {
        return mapper.checkEmailUnique(user.getEmail(), user.getUserId());
    }

    /**
     * 校验idCard是否唯一
     *
     * @param user 用户信息
     * @return 检测结果
     */
    @Override
    public boolean checkIdCardUnique(SysUserEntity user) {
        return mapper.checkIdCardUnique(user.getIdCard(), user.getUserId());
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(SysUserEntity user) {
        if (user.getUserId() != null && user.isAdmin()) {
            throw new BizException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId) {
        if (!SysUserEntity.isAdmin(SecurityUtils.getUserId())) {
            SysUserEntity user = new SysUserEntity();
            user.setUserId(userId);
            List<SysUserEntity> users = SpringUtils.getAopProxy(this).selectUserList(user);
            if (StringUtils.isEmpty(users)) {
                throw new BizException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertUser(SysUserEntity user) {
        // 新增用户信息
        int rows = mapper.insertSelective(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateUser(SysUserEntity user) {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return mapper.update(user, true);
    }

    /**
     * 用户授权角色
     *
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional
    public void insertUserAuth(Long userId, Long[] roleIds) {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(SysUserEntity user) {
        return mapper.update(user, true);
    }

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(SysUserEntity user) {
        return mapper.update(user, true);
    }

    /**
     * 修改用户头像
     *
     * @param userId 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(Long userId, String avatar) {
        return mapper.updateUserAvatar(userId, avatar) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param userId 用户信息
     * @param password 加密后的密码
     * @return 结果
     */
    @Override
    public boolean resetUserPwd(Long userId, String password) {
        SysUserEntity user = new SysUserEntity();
        user.setUserId(userId);
        user.setPassword(password);
        return this.updateById(user);
    }

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    @Override
    public boolean resetUserPwd(String userName, String password) {
        SysUserEntity user = this.getOne(SYS_USER_ENTITY.USER_NAME.eq(userName)
                .or(SYS_USER_ENTITY.PHONENUMBER.eq(userName))
                .or(SYS_USER_ENTITY.EMAIL.eq(userName)));
        user.setPassword(SecurityUtils.encryptPassword(password));
        return this.updateById(user);
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    public void insertUserRole(SysUserEntity user) {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(SysUserEntity user) {
        Long[] posts = user.getPostIds();
        if (StringUtils.isNotEmpty(posts)) {
            // 新增用户与岗位管理
            List<SysUserPostEntity> list = new ArrayList<SysUserPostEntity>(posts.length);
            for (Long postId : posts) {
                SysUserPostEntity up = new SysUserPostEntity();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     *
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds) {
        if (StringUtils.isNotEmpty(roleIds)) {
            // 新增用户与角色管理
            List<SysUserRoleEntity> list = new ArrayList<SysUserRoleEntity>(roleIds.length);
            for (Long roleId : roleIds) {
                SysUserRoleEntity ur = new SysUserRoleEntity();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserById(Long userId) {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return mapper.deleteById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds) {
        for (Long userId : userIds) {
            checkUserAllowed(new SysUserEntity(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return mapper.deleteBatchByIds(Arrays.asList(userIds));
    }

    /**
     * 导入用户数据
     *
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<SysUserEntity> userList, Boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(userList) || userList.size() == 0) {
            throw new BizException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SysUserEntity user : userList) {
            try {
                // 验证是否存在这个用户
                SysUserEntity u = mapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u)) {
                    BeanValidators.validateWithException(validator, user);
                    deptService.checkDeptDataScope(user.getDeptId());
                    String password = configService.selectConfigByKey("sys.user.initPassword");
                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    mapper.insertSelective(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                } else if (isUpdateSupport) {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    deptService.checkDeptDataScope(user.getDeptId());
                    user.setUserId(u.getUserId());
                    user.setUpdateBy(operName);
                    mapper.update(user, true);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new BizException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    /**
     * 注册用户信息
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUserEntity sysUser) {
        return this.mapper.insertSelective(sysUser) > 0;
    }

    @Override
    public boolean changePassword(ChangePasswdBody passwdBody) {
        // 该方法只接收明文密码；前端如使用AES传输，需在Controller入口先解密
        if (StringUtils.hasText(passwdBody.getNewPassword()) && StringUtils.hasText(passwdBody.getConfirmPassword())) {
            if (!passwdBody.getNewPassword().equals(passwdBody.getConfirmPassword())) {
                return false;
            }
        }
        SysUserEntity user = this.getById(passwdBody.getUserId());
        if (user == null) {
            throw new BizException("用户不存在！");
        }
        if (!SecurityUtils.matchesPassword(passwdBody.getOldPassword(), user.getPassword())) {
            throw new BizException("旧密码不正确！");
        }
        user.setPassword(SecurityUtils.encryptPassword(passwdBody.getNewPassword()));
        return this.updateById(user);
    }


    @Override
    public String validateCaptcha(String username, String uuid, String code) {
        String verifyKey = getVerifyKey(username, uuid);
        String captcha = redisCache.get(verifyKey);
        if (captcha == null) {
            throw new BizException("验证码已失效！");
        }
        if (!StringUtils.equalsIgnoreCase(code, captcha)) {
            throw new BizException("验证码不匹配！");
        }
        return verifyKey;
    }

    @Override
    public void removeCaptcha(String username, String uuid) {
        String verifyKey = getVerifyKey(username, uuid);
        redisCache.delete(verifyKey);
    }

    @Override
    public void removeCaptcha(String verifyKey) {
        if (StringUtils.isNotBlank(verifyKey))
            redisCache.delete(verifyKey);
    }

}