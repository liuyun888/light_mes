package cn.c2p.mes.module.mes.controller.app.task.vo;

import cn.c2p.mes.module.mes.controller.admin.task.vo.TaskRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "用户 App - 任务详情（报工页）")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppTaskDetailRespVO extends TaskRespVO {

    @Schema(description = "报工记录条数")
    private Long recordCount;

    @Schema(description = "工序可选不良品项")
    private List<AppDefectItemSimpleVO> defectItems;

    @Schema(description = "采集字段定义（JSON 解析后的列表）")
    private List<Map<String, Object>> collectFields;

    @Schema(description = "作业指导书 HTML")
    private String guideContent;

    @Schema(description = "作业指导图片 URL 列表")
    private List<String> guideImages;

    @Schema(description = "最近我的报工记录")
    private List<AppRecordMiniVO> recentRecords;

    @Data
    public static class AppDefectItemSimpleVO {
        private Long id;
        private String name;
    }

    @Data
    public static class AppRecordMiniVO {
        private Long id;
        private LocalDateTime createTime;
        private BigDecimal goodQty;
        private BigDecimal defectQty;
    }
}
