package cn.c2p.mes.module.backend.dal.dataobject.adminuploadgroup;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 文件上传分组 DO
 *
 * @author QQ
 */
@TableName("backend_admin_upload_group")
@KeySequence("backend_admin_upload_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUploadGroupDO extends BaseDO {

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
     * uid
     */
    private Integer uid;
    /**
     * 名称
     */
    private String name;
    /**
     * 创建时间
     */
    private Integer createtime;
    /**
     * 排序
     */
    private Integer sort;

}