package cn.c2p.mes.module.backend.dal.dataobject.workcontract;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 轻MES-电子合同 DO
 *
 * @author QQ
 */
@TableName("backend_work_contract")
@KeySequence("backend_work_contract_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkContractDO extends BaseDO {

    /**
     * 合同ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID (关联 backend_user_info.id)
     */
    private Long userId;
    /**
     * 企业ID
     */
    private Long deptId;
    /**
     * 关联任务ID (若是框架协议可为空)
     */
    private Long taskId;
    /**
     * 法大大合同编号
     */
    private String fadadaContractId;
    /**
     * 合同PDF下载/查看地址
     */
    private String downloadUrl;
    /**
     * 状态: 0-待签署, 1-签署中, 2-已签署, 3-拒签/失效
     */
    private Integer status;
    /**
     * 签署时间
     */
    private LocalDateTime signTime;

}