package cn.c2p.mes.module.backend.controller.admin.whitelist.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 客户数 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UserDateCountVO {

    //getPreAuditPage
    @Schema(description = "日期")
    private String date;
    @Schema(description = "数量")
    private Integer count;
    @Schema(description = "累计数量")
    private Integer cumulativeCount;

}