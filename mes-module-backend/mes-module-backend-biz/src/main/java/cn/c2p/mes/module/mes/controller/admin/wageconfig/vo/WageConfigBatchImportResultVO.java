package cn.c2p.mes.module.mes.controller.admin.wageconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WageConfigBatchImportResultVO {

    @Schema(description = "成功条数")
    private int successCount;
    @Schema(description = "失败条数")
    private int failCount;
    @Schema(description = "失败原因（行级）")
    private List<String> failList;

    public static WageConfigBatchImportResultVO empty() {
        return WageConfigBatchImportResultVO.builder()
                .successCount(0)
                .failCount(0)
                .failList(new ArrayList<>())
                .build();
    }
}
