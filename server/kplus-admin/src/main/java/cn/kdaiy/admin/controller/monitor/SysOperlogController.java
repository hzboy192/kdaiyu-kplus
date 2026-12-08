package cn.kdaiy.admin.controller.monitor;

import cn.kdaiy.common.basic.enums.BusinessType;
import cn.kdaiy.common.basic.vo.Response;
import cn.kdaiy.common.boot.annotation.Log;
import cn.kdaiy.common.boot.base.BaseController;
import cn.kdaiy.common.boot.core.entity.SysOperLogEntity;
import cn.kdaiy.common.boot.core.service.SysOperLogService;
import cn.kdaiy.common.boot.utils.poi.ExcelUtil;
import com.mybatisflex.core.paginate.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * 操作日志记录
 * 
 * 
 */
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperlogController extends BaseController
{
    @Resource
    private SysOperLogService operLogService;

    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    public Response<?> list(SysOperLogEntity operLog)
    {
        Page<SysOperLogEntity> page = operLogService.selectListByPage(getPage(), operLog);
        return success(page);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysOperLogEntity operLog)
    {
        List<SysOperLogEntity> list = operLogService.selectOperLogList(operLog);
        ExcelUtil<SysOperLogEntity> util = new ExcelUtil<>(SysOperLogEntity.class);
        util.exportExcel(response, list, "操作日志");
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    public Response<?> remove(@PathVariable Long[] operIds)
    {
        return toAjax(operLogService.removeByIds(Arrays.asList(operIds)));
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public Response<?> clean()
    {
        operLogService.cleanOperLog();
        return success();
    }
}
