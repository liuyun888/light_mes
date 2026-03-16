package cn.c2p.mes.module.mes.controller.admin.defectitem;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.io.IOException;

import cn.c2p.mes.framework.common.pojo.PageParam;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

import cn.c2p.mes.framework.excel.core.util.ExcelUtils;

import cn.c2p.mes.framework.apilog.core.annotation.ApiAccessLog;
import static cn.c2p.mes.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.c2p.mes.module.mes.controller.admin.defectitem.vo.*;
import cn.c2p.mes.module.mes.dal.dataobject.defectitem.DefectItemDO;
import cn.c2p.mes.module.mes.service.defectitem.DefectItemService;

@Tag(name = "管理后台 - 不良品项")
@RestController
@RequestMapping("/mes/defect-item")
@Validated
public class DefectItemController {

    @Resource
    private DefectItemService defectItemService;

    @PostMapping("/create")
    @Operation(summary = "创建不良品项")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:create')")
    public CommonResult<Long> createDefectItem(@Valid @RequestBody DefectItemSaveReqVO createReqVO) {
        return success(defectItemService.createDefectItem(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新不良品项")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:update')")
    public CommonResult<Boolean> updateDefectItem(@Valid @RequestBody DefectItemSaveReqVO updateReqVO) {
        defectItemService.updateDefectItem(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除不良品项")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('mes:defect-item:delete')")
    public CommonResult<Boolean> deleteDefectItem(@RequestParam("id") Long id) {
        defectItemService.deleteDefectItem(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得不良品项")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:query')")
    public CommonResult<DefectItemRespVO> getDefectItem(@RequestParam("id") Long id) {
        DefectItemDO defectItem = defectItemService.getDefectItem(id);
        return success(BeanUtils.toBean(defectItem, DefectItemRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得不良品项分页")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:query')")
    public CommonResult<PageResult<DefectItemRespVO>> getDefectItemPage(@Valid DefectItemPageReqVO pageReqVO) {
        PageResult<DefectItemDO> pageResult = defectItemService.getDefectItemPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DefectItemRespVO.class));
    }

    @GetMapping("/list-all-simple")
    @Operation(summary = "获得全部不良品项列表（下拉）")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:query')")
    public CommonResult<List<DefectItemRespVO>> getDefectItemList() {
        List<DefectItemDO> list = defectItemService.getDefectItemList();
        return success(BeanUtils.toBean(list, DefectItemRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出不良品项 Excel")
    @PreAuthorize("@ss.hasPermission('mes:defect-item:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDefectItemExcel(@Valid DefectItemPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DefectItemDO> list = defectItemService.getDefectItemPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "不良品项.xls", "数据", DefectItemRespVO.class,
                        BeanUtils.toBean(list, DefectItemRespVO.class));
    }

}