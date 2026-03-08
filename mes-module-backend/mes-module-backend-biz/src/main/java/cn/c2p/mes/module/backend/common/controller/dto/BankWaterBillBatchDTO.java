package cn.c2p.mes.module.backend.common.controller.dto;

import cn.c2p.mes.framework.mq.redis.core.stream.AbstractRedisStreamMessage;
import lombok.Data;

import java.util.List;

/**
 * @author A
 */
@Data
public class BankWaterBillBatchDTO extends AbstractRedisStreamMessage {
    private List<Long> waterBillIds;
}
