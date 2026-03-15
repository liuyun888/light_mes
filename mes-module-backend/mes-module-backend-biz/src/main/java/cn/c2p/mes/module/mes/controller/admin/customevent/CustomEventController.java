package cn.c2p.mes.module.mes.controller.admin.customevent;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.mes.controller.admin.customevent.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.customevent.CustomEventDO;
import cn.c2p.mes.module.mes.service.customevent.CustomEventService;

@Tag(name = "管理后台 - 自定义事件规则（自动化触发配置）")
@RestController
@RequestMapping("/mes/custom-event")
@Validated
public class CustomEventController {

    @Resource
    private CustomEventService customEventService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义事件规则（自动化触发配置）")
    @PreAuthorize("@ss.hasPermission('mes:custom-event:create')")
    public CommonResult<Long> createCustomEvent(@Valid @RequestBody CustomEventSaveReqVO createReqVO) {
        return success(customEventService.createCustomEvent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义事件规则（自动化触发配置）")
    @PreAuthorize("@ss.hasPermission('mes:custom-event:update')")
    public CommonResult<Boolean> updateCustomEvent(@Valid @RequestBody CustomEventSaveReqVO updateReqVO) {
        customEventService.updateCustomEvent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义事件规则（自动化触发配置）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:custom-event:delete')")
    public CommonResult<Boolean> deleteCustomEvent(@RequestParam("id") Long id) {
        customEventService.deleteCustomEvent(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义事件规则（自动化触发配置）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:custom-event:query')")
    public CommonResult<CustomEventRespVO> getCustomEvent(@RequestParam("id") Long id) {
        CustomEventDO customEvent = customEventService.getCustomEvent(id);
        return success(BeanUtils.toBean(customEvent, CustomEventRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义事件规则（自动化触发配置）分页")
    @PreAuthorize("@ss.hasPermission('mes:custom-event:query')")
    public CommonResult<PageResult<CustomEventRespVO>> getCustomEventPage(@Valid CustomEventPageReqVO pageReqVO) {
        PageResult<CustomEventDO> pageResult = customEventService.getCustomEventPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomEventRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出自定义事件规则（自动化触发配置） Excel")
    @PreAuthorize("@ss.hasPermission('mes:custom-event:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCustomEventExcel(@Valid CustomEventPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CustomEventDO> list = customEventService.getCustomEventPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "自定义事件规则（自动化触发配置）.xls", "数据", CustomEventRespVO.class,
                        BeanUtils.toBean(list, CustomEventRespVO.class));
    }

}