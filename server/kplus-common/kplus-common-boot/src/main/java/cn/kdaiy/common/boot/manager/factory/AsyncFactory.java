package cn.kdaiy.common.boot.manager.factory;

import cn.kdaiy.common.basic.Constants;
import cn.kdaiy.common.boot.core.entity.SysLogininforEntity;
import cn.kdaiy.common.boot.core.entity.SysOperLogEntity;
import cn.kdaiy.common.boot.core.service.SysLogininforService;
import cn.kdaiy.common.boot.core.service.SysOperLogService;
import cn.kdaiy.common.boot.utils.ServletUtils;
import cn.kdaiy.common.boot.utils.SpringUtils;
import cn.kdaiy.common.boot.utils.ip.AddressUtils;
import cn.kdaiy.common.boot.utils.ip.IpUtils;
import eu.bitwalker.useragentutils.UserAgent;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.TimerTask;

/**
 * 异步工厂（产生任务用）
 * 
 * 
 */
public class AsyncFactory
{
    private static final Logger sys_user_logger = LoggerFactory.getLogger("sys-user");

    /**
     * 记录登录信息
     * 
     * @param username 用户名
     * @param status 状态
     * @param message 消息
     * @param args 列表
     * @return 任务task
     */
    public static TimerTask recordLogininfor(final String username, final String status, final String message,
            final Object... args)
    {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddr();
        return new TimerTask()
        {
            @Override
            public void run()
            {
                String address = AddressUtils.getRealAddressByIP(ip);
                StringBuilder s = new StringBuilder();
                s.append("[").append(ip).append("]");
                s.append("[").append(address).append("]");
                s.append("[").append(username).append("]");
                s.append("[").append(status).append("]");
                s.append("[").append(message).append("]");
                // 打印信息到日志
                sys_user_logger.info(s.toString(), args);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();
                // 封装对象
                SysLogininforEntity logininfor = new SysLogininforEntity();
                logininfor.setUserName(username);
                logininfor.setIpaddr(ip);
                logininfor.setLoginLocation(address);
                logininfor.setBrowser(browser);
                logininfor.setOs(os);
                logininfor.setMsg(message);
                logininfor.setLoginTime(new Date());
                // 日志状态
                if (StringUtils.equalsAny(status, Constants.SUCCESS, Constants.LOGOUT, Constants.REGISTER))
                {
                    logininfor.setStatus(Constants.SUCCESS_CHAR_0);
                }
                else if (Constants.FAILURE.equals(status))
                {
                    logininfor.setStatus(Constants.FAIL_CHAR_1);
                }
                // 插入数据
                SpringUtils.getBean(SysLogininforService.class).insertLogininfor(logininfor);
            }
        };
    }

    /**
     * 操作日志记录
     * 
     * @param operLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOper(final SysOperLogEntity operLog)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                // 远程查询操作地点
                operLog.setOperLocation(AddressUtils.getRealAddressByIP(operLog.getOperIp()));
                SpringUtils.getBean(SysOperLogService.class).insertOperlog(operLog);
            }
        };
    }
}
