package cn.c2p.mes.module.mes.controller.app.record;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.mes.controller.admin.record.vo.RecordBatchApproveResultVO;
import cn.c2p.mes.module.mes.controller.admin.record.vo.RecordPageReqVO;
import cn.c2p.mes.module.mes.controller.admin.record.vo.RecordRespVO;
import cn.c2p.mes.module.mes.controller.admin.record.vo.RecordSaveReqVO;
import cn.c2p.mes.module.mes.controller.app.record.vo.AppRecordApproveReqVO;
import cn.c2p.mes.module.mes.controller.app.record.vo.AppRecordBatchApproveReqVO;
import cn.c2p.mes.module.mes.controller.app.record.vo.AppRecordCreateRespVO;
import cn.c2p.mes.module.mes.service.record.RecordService;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 报工")
@RestController
@RequestMapping("/mes/record")
@Validated
public class AppRecordController {

    @Autowired
    private RecordService recordService;

    @PostMapping("/create")
    @Operation(summary = "提交报工（报工人自动取当前登录用户，body.userId 可忽略）")
    public CommonResult<AppRecordCreateRespVO> create(@Valid @RequestBody RecordSaveReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(recordService.createRecordForApp(reqVO, userId));
    }

    @GetMapping("/my-page")
    @Operation(summary = "我的报工分页")
    public CommonResult<PageResult<RecordRespVO>> myPage(@Valid RecordPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        return success(recordService.getMyRecordPage(pageReqVO, userId));
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "修改自己的待审批报工")
    public CommonResult<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody RecordSaveReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(UNAUTHORIZED);
        }
        reqVO.setId(id);
        recordService.updateRecordForApp(reqVO, userId);
        return success(true);
    }

    @GetMapping("/page")
    @Operation(summary = "报工分页（管理员/审批人视角，与 PC 端一致）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<PageResult<RecordRespVO>> page(@Valid RecordPageReqVO pageReqVO) {
        return success(recordService.getRecordPage(pageReqVO));
    }

    @GetMapping("/pending-approve")
    @Operation(summary = "待审批报工分页")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<PageResult<RecordRespVO>> pendingApprove(@Valid RecordPageReqVO pageReqVO) {
        pageReqVO.setStatus(0);
        return success(recordService.getRecordPage(pageReqVO));
    }

    @PostMapping("/approve/{id}")
    @Operation(summary = "单条审批通过")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<Boolean> approve(@PathVariable("id") Long id,
                                         @RequestBody(required = false) AppRecordApproveReqVO body) {
        String remark = body != null ? StrUtil.nullToDefault(body.getRemark(), "") : "";
        recordService.approveRecord(id, remark);
        return success(true);
    }

    @PostMapping("/batch-approve")
    @Operation(summary = "批量审批通过")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<RecordBatchApproveResultVO> batchApprove(@Valid @RequestBody AppRecordBatchApproveReqVO body) {
        return success(recordService.batchApproveRecord(body.getIds()));
    }

    @PostMapping("/cancel-approve/{id}")
    @Operation(summary = "取消审批（已审批→待审批）")
    @PreAuthorize("@ss.hasPermission('mes:record:approve')")
    public CommonResult<Boolean> cancelApprove(@PathVariable("id") Long id) {
        recordService.cancelApproveRecord(id);
        return success(true);
    }
}
