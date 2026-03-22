package cn.c2p.mes.module.mes.controller.admin.record.vo;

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
public class RecordBatchApproveResultVO {

    private int successCount;
    private int failCount;

    @Builder.Default
    private List<String> failList = new ArrayList<>();
}
