package cn.c2p.mes.module.backend.controller.admin.whitelist.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 首页统计（轻MES业务）Response VO")
@Data
@ExcelIgnoreUnannotated
public class IndexVO {

    @Schema(description = "机构余额（预留）")
    private BigDecimal remainAmount;

    // ========== 任务 ==========
    @Schema(description = "任务总数")
    private Long taskCount;
    @Schema(description = "任务-昨日新增")
    private Long taskYesterday;
    @Schema(description = "任务-本月新增")
    private Long taskMonth;

    // ========== 订单 ==========
    @Schema(description = "订单总数")
    private Long orderCount;
    @Schema(description = "订单-昨日新增")
    private Long orderYesterday;
    @Schema(description = "订单-本月新增")
    private Long orderMonth;

    // ========== 待审核订单 ==========
    @Schema(description = "待审核订单数")
    private Long pendingAuditCount;
    @Schema(description = "待审核订单-昨日新增")
    private Long pendingAuditYesterday;
    @Schema(description = "待审核订单-本月新增")
    private Long pendingAuditMonth;

    // ========== 已签约合同 ==========
    @Schema(description = "已签约合同数")
    private Long signedContractCount;
    @Schema(description = "已签约-昨日新增")
    private Long signedContractYesterday;
    @Schema(description = "已签约-本月新增")
    private Long signedContractMonth;

    // ========== 结算金额（实发汇总） ==========
    @Schema(description = "已发放金额合计")
    private BigDecimal commissionTotal;
    @Schema(description = "已发放金额-昨日")
    private BigDecimal commissionYesterday;
    @Schema(description = "已发放金额-本月")
    private BigDecimal commissionMonth;

    // ========== 员工/用户数 ==========
    @Schema(description = "员工总数")
    private Long userCount;
    @Schema(description = "员工-昨日新增")
    private Long userYesterday;
    @Schema(description = "员工-本月新增")
    private Long userMonth;

    @Schema(description = "最近30天订单数量趋势（折线图）")
    private List<UserDateCountVO> orderDateCountVOList;
}
