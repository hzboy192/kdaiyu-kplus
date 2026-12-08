package cn.kdaiy.common.boot.core.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志记录 实体类。
 *
 * @author hzboy192
 * @since v1
 */
@Data
@EqualsAndHashCode(of = {"operId"}, callSuper = false)
@Table(value = "sys_oper_log")
public class SysOperLogEntity {

    /**
     * 日志主键
     */
    @Id(keyType = KeyType.Auto)
    private Long operId;

    /**
     * 模块标题
     */
    @Column(value = "title")
    private String title;

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    @Column(value = "business_type")
    private Integer businessType;

    /**
     * 方法名称
     */
    @Column(value = "method")
    private String method;

    /**
     * 请求方式
     */
    @Column(value = "request_method")
    private String requestMethod;

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    @Column(value = "operator_type")
    private Integer operatorType;

    /**
     * 操作人员
     */
    @Column(value = "oper_name")
    private String operName;

    /**
     * 部门名称
     */
    @Column(value = "dept_name")
    private String deptName;

    /**
     * 请求URL
     */
    @Column(value = "oper_url")
    private String operUrl;

    /**
     * 主机地址
     */
    @Column(value = "oper_ip")
    private String operIp;

    /**
     * 操作地点
     */
    @Column(value = "oper_location")
    private String operLocation;

    /**
     * 请求参数
     */
    @Column(value = "oper_param")
    private String operParam;

    /**
     * 返回参数
     */
    @Column(value = "json_result")
    private String jsonResult;

    /**
     * 操作状态（0正常 1异常）
     */
    @Column(value = "status")
    private String status;

    /**
     * 错误消息
     */
    @Column(value = "error_msg")
    private String errorMsg;

    /**
     * 操作时间
     */
    @Column(value = "oper_time")
    private Date operTime;

    
    @Column(value = "cost_time")
    private Long costTime;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @Column(ignore = true)
    private Map<String, Object> params;

    public Map<String, Object> getParams() {
        if (params == null) {
            params = new HashMap<>();
        }
        return params;
    }
}
