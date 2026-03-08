package cn.c2p.mes.module.backend.dal.dataobject.commissionflow;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 佣金流水-保服 API 调用日志 DO
 */
@TableName("backend_commission_flow_api_log")
@KeySequence("backend_commission_flow_api_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommissionFlowApiLogDO extends BaseDO {

    @TableId
    private Long id;
    /** 佣金流水 ID */
    private Long commissionFlowId;
    /** 步骤序号 */
    private Integer stepOrder;
    /** 步骤名称，如：查询余额、支付 */
    private String stepName;
    /** 请求 URL */
    private String url;
    /** 请求头（JSON 或文本） */
    private String requestHeaders;
    /** 请求报文 */
    private String requestBody;
    /** 响应报文 */
    private String responseBody;
}
