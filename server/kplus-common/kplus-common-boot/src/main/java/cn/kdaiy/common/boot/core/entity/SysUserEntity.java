package cn.kdaiy.common.boot.core.entity;

import cn.kdaiy.common.boot.annotation.Excel;
import cn.kdaiy.common.boot.annotation.Excel.ColumnType;
import cn.kdaiy.common.boot.annotation.Excel.Type;
import cn.kdaiy.common.boot.annotation.Excels;
import cn.kdaiy.common.boot.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 用户信息表 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"userId"}, callSuper = false)
@NoArgsConstructor
@Table(value = "sys_user")
public class SysUserEntity extends BaseEntity {

    /**
     * 用户ID
     */
    @Id(keyType = KeyType.Auto)
    @Excel(name = "用户序号", type = Type.EXPORT, cellType = ColumnType.NUMERIC, prompt = "用户编号")
    private Long userId;

    /**
     * 部门ID
     */
    @Column(value = "dept_id")
    @Excel(name = "部门编号", type = Type.IMPORT)
    private Long deptId;

    /**
     * 用户账号
     */
    @Column(value = "user_name")
    @Excel(name = "登录名称")
    private String userName;

    /**
     * 用户昵称
     */
    @Column(value = "nick_name")
    @Excel(name = "用户名称")
    private String nickName;

    /**
     * 用户类型（00系统用户）
     */
    @Column(value = "user_type")
    private String userType;

    /**
     * 用户邮箱
     */
    @Column(value = "email")
    @Excel(name = "用户邮箱")
    private String email;

    /**
     * 手机号码
     */
    @Column(value = "phonenumber")
    @Excel(name = "手机号码", cellType = ColumnType.TEXT)
    private String phonenumber;

    /**
     * 身份证号
     */
    @Column(value = "id_card")
    @Excel(name = "身份证号", cellType = ColumnType.TEXT)
    private String idCard;

    /**
     * 用户性别（0男 1女 2未知）
     */
    @Column(value = "sex")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    /**
     * 头像地址
     */
    @Column(value = "avatar")
    private String avatar;

    /**
     * 密码
     */
    @Column(value = "password")
    private String password;

    /**
     * 帐号状态（0正常 1停用）
     */
    @Column(value = "status")
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @Column(value = "del_flag")
    private String delFlag;

    /**
     * 最后登录IP
     */
    @Column(value = "login_ip")
    @Excel(name = "最后登录IP", type = Type.EXPORT)
    private String loginIp;

    /**
     * 最后登录时间
     */
    @Column(value = "login_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    private Date loginDate;

    // @Column(ignore = true)
    private List<SysRoleEntity> roles;

    // @Column(ignore = true)
    @Excels({
            @Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT),
            @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)
    })
    private SysDeptEntity dept;

    /** 角色组 */
    @Column(ignore = true)
    private Long[] roleIds;

    /** 岗位组 */
    @Column(ignore = true)
    private Long[] postIds;

    /** 角色ID */
    @Column(ignore = true)
    private Long roleId;

    public boolean isAdmin()
    {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

    public SysUserEntity(Long userId) {
        this.userId = userId;
    }

}
