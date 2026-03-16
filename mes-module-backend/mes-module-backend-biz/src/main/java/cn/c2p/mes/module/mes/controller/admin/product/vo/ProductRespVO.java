package cn.c2p.mes.module.mes.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;

@Schema(description = "管理后台 - 产品定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProductRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11686")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "产品编号（创建后不可修改）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品编号（创建后不可修改）")
    private String code;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("产品名称")
    private String name;

    @Schema(description = "规格型号")
    @ExcelProperty("规格型号")
    private String spec;

    @Schema(description = "计量单位ID，关联 mes_unit.id", example = "16731")
    @ExcelProperty("计量单位ID，关联 mes_unit.id")
    private Long unitId;

    @Schema(description = "计量单位名称")
    @ExcelProperty("计量单位名称")
    private String unitName;

    @Schema(description = "默认工艺路线ID，关联 mes_route.id", example = "3664")
    @ExcelProperty("默认工艺路线ID，关联 mes_route.id")
    private Long defaultRouteId;

    @Schema(description = "默认工艺路线名称")
    @ExcelProperty("默认工艺路线名称")
    private String defaultRouteName;

    @Schema(description = "当前库存数量（由入库/出库自动维护）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("当前库存数量（由入库/出库自动维护）")
    private BigDecimal stockQty;

    @Schema(description = "库存预警数量，低于该值时报警")
    @ExcelProperty("库存预警数量，低于该值时报警")
    private BigDecimal stockWarnQty;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    @ExcelProperty("自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}