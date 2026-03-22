package cn.c2p.mes.module.mes.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "报工批量导入结果")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordImportResultVO {

    private int successCount;
    private int failCount;

    @Builder.Default
    private List<String> failList = new ArrayList<>();
}
