package cn.c2p.mes.module.backend.common.controller.dto;

import cn.c2p.mes.framework.mq.redis.core.stream.AbstractRedisStreamMessage;
import lombok.Data;

/**
 * @author A
 */
@Data
public class BankWaterBillDTO extends AbstractRedisStreamMessage {
    private Long waterBillId;
}
