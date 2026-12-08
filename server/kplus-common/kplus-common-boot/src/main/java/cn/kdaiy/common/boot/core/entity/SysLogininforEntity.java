package cn.kdaiy.common.boot.core.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统访问记录 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@Table(value = "sys_logininfor")
public class SysLogininforEntity {

    /**
     * 访问ID
     */
    @Id(keyType = KeyType.Auto)
    private Long infoId;

    /**
     * 用户账号
     */
    @Column(value = "user_name")
    private String userName;

    /**
     * 登录IP地址
     */
    @Column(value = "ipaddr")
    private String ipaddr;

    /**
     * 登录地点
     */
    @Column(value = "login_location")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Column(value = "browser")
    private String browser;

    /**
     * 操作系统
     */
    @Column(value = "os")
    private String os;

    /**
     * 登录状态（0成功 1失败）
     */
    @Column(value = "status")
    private String status;

    /**
     * 提示消息
     */
    @Column(value = "msg")
    private String msg;

    /**
     * 访问时间
     */
    @Column(value = "login_time")
    private Date loginTime;


    /** 请求参数 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Column(ignore = true)
    private Map<String, Object> params;

    public Map<String, Object> getParams()
    {
        if (params == null)
        {
            params = new HashMap<>();
        }
        return params;
    }

}
