package cn.c2p.mes.module.mes.controller.admin.dashboard;

import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.module.mes.controller.admin.dashboard.vo.BoardDataRespVO;
import cn.c2p.mes.module.mes.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.c2p.mes.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 车间大屏（轮询数据）")
@RestController
@RequestMapping("/mes/board")
@Validated
public class BoardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/data")
    @Operation(summary = "车间看板数据（WebSocket 未接时轮询）")
    @PreAuthorize("@ss.hasPermission('mes:record:query')")
    public CommonResult<BoardDataRespVO> getBoardData() {
        return success(dashboardService.getBoardData());
    }

}
