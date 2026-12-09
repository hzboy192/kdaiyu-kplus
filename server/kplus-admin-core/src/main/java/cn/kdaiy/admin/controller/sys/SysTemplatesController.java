package cn.kdaiy.admin.controller.sys;

import cn.kdaiy.common.basic.utils.StringUtils;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.base.BaseController;
import cn.kdaiy.common.boot.core.entity.SysTemplatesEntity;
import cn.kdaiy.common.boot.core.service.SysTemplatesService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 模板管理
 *
 * @author hzboy192
 * @since v1
 */
@RestController
@RequestMapping("/system/templates")
public class SysTemplatesController extends BaseController {

    @Resource
    private SysTemplatesService sysTemplatesService;

    /**
     * 分页查询模板数据
     *
     * @param entity 分页对象
     * @return 分页对象
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.isAdmin()")
    public Response<?> page(SysTemplatesEntity entity) {
        return Response.success(sysTemplatesService.selectListByPage(getPage(), entity));
    }

    /**
     * 根据主键获取详细信息。
     *
     * @param id sysTemplates主键
     * @return 模板数据详情
     */
    @GetMapping("/{id}")
    public Response<?> getInfo(@PathVariable Number id) {
        return Response.success(sysTemplatesService.getById(id));
    }

    /**
     * 添加模板数据
     *
     * @param sysTemplates 模板数据
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PostMapping
    @PreAuthorize("@ss.isAdmin()")
    public Response<?> save(@RequestBody SysTemplatesEntity sysTemplates) {
        try {
            sysTemplatesService.saveOrUpdate(sysTemplates);
        } catch (DuplicateKeyException e) {
            return Response.bizError("tplKey", StringUtils.format("模板{}数据已存在", sysTemplates.getTplKey()));
        }
        return success();
    }

    /**
     * 更新模板数据
     *
     * @param entity 模板数据
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @PutMapping
    @PreAuthorize("@ss.isAdmin()")
    public Response<?> update(@RequestBody SysTemplatesEntity entity) {
        return Response.success(sysTemplatesService.updateById(entity));
    }

    /**
     * 删除模板数据
     *
     * @param id 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.isAdmin()")
    public Response<?> remove(@PathVariable Number... id) {
        return Response.success(sysTemplatesService.removeByIds(Arrays.asList(id)));
    }

}