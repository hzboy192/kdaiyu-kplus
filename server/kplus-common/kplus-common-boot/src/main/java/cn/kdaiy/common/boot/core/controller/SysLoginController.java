package cn.kdaiy.common.boot.core.controller;

import cn.kdaiy.common.basic.utils.secure.AESUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.core.entity.SysMenuEntity;
import cn.kdaiy.common.boot.core.entity.SysUserEntity;
import cn.kdaiy.common.boot.core.model.LoginBody;
import cn.kdaiy.common.boot.core.model.LoginUser;
import cn.kdaiy.common.boot.core.service.SysLoginService;
import cn.kdaiy.common.boot.core.service.SysMenuService;
import cn.kdaiy.common.boot.core.service.SysPermissionService;
import cn.kdaiy.common.boot.core.service.UserSecurityTokenService;
import cn.kdaiy.common.boot.utils.SecurityUtils;
import cn.kdaiy.common.boot.utils.ip.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 登录验证
 */
@RestController
@Slf4j
public class SysLoginController
{
    @Resource
    private SysLoginService loginService;

    @Resource
    private SysMenuService menuService;

    @Resource
    private SysPermissionService permissionService;

    @Resource
    private UserSecurityTokenService tokenService;

    /**
     * 用户登录
     * <p>
     * 用户登录服务，登录成功后服务会返回token,前端需要缓存。后续所有请求都必须在header['Authorization'] 中携带该token。<br/>
     * 验证码会在用户登录失败3次后出现，若输入了验证码需要提供code. <br/>
     * </p>
     * <p>
     * 注意：用户密码明文传输不符合安全规范，建议前端先加密，然后传递给后端。如 原始密码：superadmin#2501 加密后传递给后端：pviBTP2lRDqnhonEq9QqrQ==<br/>
     *
     * </p>
     * <p>
     * 加密工具：<a href="https://www.mklab.cn/utils/aes">AES在线加密工具</a>、
     * <a href="https://www.bejson.com/encrypt/bcrpyt_encode/">Bcrpyt在线加解密工具</a>
     * AES加密的key和iv后端配置，前端需要保持一致对下面代码进行修改使用即可。
     * </p>
     * <p>
     * AES加密参考示例：(先安装pnpm install crypto-js)
     * </p>
     *
     * <pre>
     * import CryptoJS from 'crypto-js'
     *
     * const key = CryptoJS.enc.Utf8.parse('y0JlFPK2EJkUI+MYny8m/01OAtNx4VYs')
     * const iv = CryptoJS.enc.Utf8.parse('+mjC6zx4Djvb0OuJ')
     * const aesCfg = { iv, mode: CryptoJS.mode.CBC, padding: CryptoJS.pad.Pkcs7 }
     * // AES加密
     * export function encrypt(text, keyIv) {
     *   if (keyIv) {
     *     return CryptoJS.AES.encrypt(text, key, Object.assign({}, aesCfg, { iv: CryptoJS.enc.Utf8.parse(keyIv) })).toString()
     *   }
     *   return CryptoJS.AES.encrypt(text, key, aesCfg).toString()
     * }
     *
     * // AES解密
     * export function decrypt(text, keyIv) {
     *   let decrypt = ''
     *   if (keyIv) {
     *     decrypt = CryptoJS.AES.decrypt(text, key, Object.assign({}, aesCfg, { iv: CryptoJS.enc.Utf8.parse(keyIv) }))
     *   } else {
     *     decrypt = CryptoJS.AES.decrypt(text, key, aesCfg)
     *   }
     *   return CryptoJS.enc.Utf8.stringify(decrypt).toString()
     * }
     * </pre>
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public Response<?> login(@RequestBody @Valid LoginBody loginBody, HttpServletRequest request, HttpServletResponse response)
    {
        String ipAddress = IpUtils.getIpAddr(request);
        log.info("登录请求，ip:{},username:{}", ipAddress, loginBody.getUsername());
        // 前端密码使用AES加密传输，进入认证前先解密，数据库只保存BCrypt(明文)
        try {
            loginBody.setPassword(AESUtils.decrypt(loginBody.getPassword()));
        } catch (RuntimeException e) {
            return Response.bizError("用户名或密码错误！");
        }
        String token = "";
        Cookie[] cookie = request.getCookies();
        if (ArrayUtils.contains(cookie, "uuid")) {
            // 获取cookie中的token来登录。
            String uuid = Arrays.stream(request.getCookies()).filter(c -> c.getName().equals("uuid")).findFirst().get().getValue();
            loginBody.setUuid(uuid);
            token = loginService.loginRememberMe(loginBody);
        } else {
            // 生成令牌
            token = loginService.login(loginBody);
            if (BooleanUtils.isTrue(loginBody.getRememberMe())) {
                response.addCookie(new Cookie("uuid", token));
            }
        }
        return Response.success(token, "登录成功！");
    }

    /**
     * 获取登录用户信息
     * <p>
     * 前端登录成功后获取用户信息缓存，前端需要缓存。后续所有请求都必须在header['Authorization'] 中携带该token。<br/>
     * 
     * @return 用户信息
     */
    @GetMapping("current")
    public Response<?> getInfo()
    {
        SysUserEntity user = SecurityUtils.getLoginUser().getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        Response<?> res = Response.success();
        res.put("user", user);
        res.put("roles", roles);
        res.put("permissions", permissions);
        return res;
    }

    /**
     * 用户认证（令牌+信息）
     * <p>
     * 该服务是将login和current 服务逻辑合二为一，方便前端调用。
     * </p>
     * @return 用户信息和令牌
     */
    @PostMapping("/auth")
    public Response<?> auth(@RequestBody LoginBody loginBody, HttpServletRequest request, HttpServletResponse response) {
        Response<?> loginInfo = login(loginBody, request, response);
        String auth = (String) loginInfo.getData();
        LoginUser user = tokenService.getLoginUser(auth);
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user.getUser());
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user.getUser());
        Response<?> info = Response.success();
        info.put("user", user.getUser());
        info.put("roles", roles);
        info.put("permissions", permissions);
        info.put("token", auth);
        return info;
    }
    
    /**
     * 获取路由信息
     * <p>
     * 获取用户菜单信息
     * </p>
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public Response<?> getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenuEntity> menus = menuService.selectMenuTreeByUserId(userId);
        return Response.success(menuService.buildMenus(menus));
    }
}
