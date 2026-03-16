package cn.c2p.mes.module.mes.controller.admin.product.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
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

    @Schema(description = "是否只看库存预警产品")
    private Boolean stockWarn;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}