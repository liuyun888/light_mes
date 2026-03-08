package cn.c2p.mes.module.backend.dal.dataobject.whitelist;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * ip白名单 DO
 *
 * @author QQ
 */
@TableName("backend_whitelist")
@KeySequence("backend_whitelist_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhitelistDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * ip
     */
    private String ip;
    /**
     * 加密后的ip
     */
    private String secretKey;

}