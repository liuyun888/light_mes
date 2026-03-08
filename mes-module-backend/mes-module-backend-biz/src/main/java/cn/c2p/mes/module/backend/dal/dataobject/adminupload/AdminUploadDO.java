package cn.c2p.mes.module.backend.dal.dataobject.adminupload;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 文件上传 DO
 *
 * @author QQ
 */
@TableName("backend_admin_upload")
@KeySequence("backend_admin_upload_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUploadDO extends BaseDO {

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
     * 目录
     */
    private String dir;
    /**
     * url
     */
    private String url;
    /**
     * 类型
     */
    private String type;
    /**
     * 大小
     */
    private String size;
    /**
     * bsize
     */
    private Integer bsize;
    /**
     * 宽
     */
    private Integer width;
    /**
     * 高
     */
    private Integer height;
    /**
     * 创建时间
     */
    private Integer createtime;
    /**
     * 平台
     */
    private String platform;
    /**
     * 是否删除
     */
    private Boolean isdel;
    /**
     * gid
     */
    private Integer gid;

}