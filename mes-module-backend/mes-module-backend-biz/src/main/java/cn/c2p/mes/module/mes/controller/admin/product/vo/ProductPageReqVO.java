package cn.c2p.mes.module.mes.controller.admin.product.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 产品定义分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProductPageReqVO extends PageParam {

    @Schema(description = "产品编号（创建后不可修改）")
    private String code;

    @Schema(description = "产品名称", example = "李四")
    private String name;

    @Schema(description = "规格型号")
    private String spec;

    @Schema(description = "计量单位ID，关联 mes_unit.id", example = "16731")
    private Long unitId;

    @Schema(description = "默认工艺路线ID，关联 mes_route.id", example = "3664")
    private Long defaultRouteId;

    @Schema(description = "当前库存数量（由入库/出库自动维护）")
    private BigDecimal stockQty;

    @Schema(description = "库存预警数量，低于该值时报警")
    private BigDecimal stockWarnQty;

    @Schema(description = "自定义字段 JSON Map<String,Object>")
    private String customFields;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}