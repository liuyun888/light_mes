package cn.c2p.mes.module.backend.common.controller.dto;

import cn.c2p.mes.framework.mq.redis.core.stream.AbstractRedisStreamMessage;
import lombok.Data;

import java.util.List;

/**
 * @author A
 */
@Data
public class ExportElectronicBillDirectDTO extends AbstractRedisStreamMessage {
    private List<Long> idList;

    private Integer tableYear;
}
