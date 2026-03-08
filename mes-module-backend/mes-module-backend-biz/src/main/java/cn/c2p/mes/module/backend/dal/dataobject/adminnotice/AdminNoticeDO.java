package cn.c2p.mes.module.backend.dal.dataobject.adminnotice;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 消息通知 DO
 *
 * @author QQ
 */
@TableName("backend_admin_notice")
@KeySequence("backend_admin_notice_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminNoticeDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Integer id;
    /**
     * aid
     */
    private Integer aid;
    /**
     * bid
     */
    private Integer bid;
    /**
     * uid
     */
    private Integer uid;
    /**
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     * 创建时间
     */
    private Integer createtime;
    /**
     * 是否已读
     */
    private Boolean isread;
    /**
     * 读取时间
     */
    private Integer readtime;
    /**
     * 0系统发送 1总后台发送 2管理员发送
     */
    private Integer type;
    /**
     * org_id
     */
    private Long orgId;
    /**
     * 录入人
     */
    private Long createAdmin;
    /**
     * 保单号
     */
    private String policyNo;

}