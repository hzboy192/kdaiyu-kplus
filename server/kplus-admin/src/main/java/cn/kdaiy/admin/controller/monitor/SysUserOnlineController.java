package cn.kdaiy.admin.controller.monitor;

import cn.kdaiy.admin.domain.SysUserOnline;
import cn.kdaiy.admin.service.SysUserOnlineService;
import cn.kdaiy.common.basic.CacheConstants;
import cn.kdaiy.common.basic.enums.BusinessType;
import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.Log;
import cn.kdaiy.common.boot.base.BaseController;
import cn.kdaiy.common.boot.beans.RedisCache;
import cn.kdaiy.common.boot.core.model.LoginUser;
import com.mybatisflex.core.paginate.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 在线用户监控
 * 
 * 
 */
@RestController
@RequestMapping("/monitor/online")
public class SysUserOnlineController extends BaseController
{
    @Resource
    private SysUserOnlineService userOnlineService;

    @Resource
    private RedisCache redisCache;

    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @GetMapping("/list")
    public Response<?> list(String ipaddr, String userName, int pageNum, int pageSize)
    {
        Collection<String> keys = redisCache.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        List<SysUserOnline> userOnlineList = new ArrayList<>();
        for (String key : keys)
        {
            LoginUser user = redisCache.get(key);
            if (StringUtils.isNotEmpty(ipaddr) && StringUtils.isNotEmpty(userName))
            {
                userOnlineList.add(userOnlineService.selectOnlineByInfo(ipaddr, userName, user));
            }
            else if (StringUtils.isNotEmpty(ipaddr))
            {
                userOnlineList.add(userOnlineService.selectOnlineByIpaddr(ipaddr, user));
            }
            else if (StringUtils.isNotEmpty(userName) && StringUtils.isNotNull(user.getUser()))
            {
                userOnlineList.add(userOnlineService.selectOnlineByUserName(userName, user));
            }
            else
            {
                userOnlineList.add(userOnlineService.loginUserToUserOnline(user));
            }
        }
        Collections.reverse(userOnlineList);
        userOnlineList.removeAll(Collections.singleton(null));
        Page<SysUserOnline> page = Page.of(pageNum, pageSize);
        page.setTotalRow(userOnlineList.size());
        page.setRecords(userOnlineList);
        return success(page);
    }

    /**
     * 强退用户
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @DeleteMapping("/{tokenId}")
    public Response<?> forceLogout(@PathVariable String tokenId)
    {
        redisCache.delete(CacheConstants.LOGIN_TOKEN_KEY + tokenId);
        return success();
    }
}
