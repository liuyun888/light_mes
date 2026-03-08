package cn.c2p.mes.module.backend.dal.dataobject.adminusergroup;

import cn.c2p.mes.framework.tenant.core.db.TenantBaseDO;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 保服管理员分组 DO
 *
 * @author QQ
 */
@TableName("backend_admin_user_group")
@KeySequence("backend_admin_user_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserGroupDO extends TenantBaseDO {

    /**
     * id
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
     * sort
     */
    private Integer sort;
    /**
     * name
     */
    private String name;
    /**
     * status
     */
    private Boolean status;
    /**
     * createtime
     */
    private Integer createtime;
    /**
     * remark
     */
    private String remark;
    /**
     * auth_data
     */
    private String authData;
    /**
     * wxauth_data
     */
    private String wxauthData;
    /**
     * notice_auth_data
     */
    private String noticeAuthData;
    /**
     * hexiao_auth_data
     */
    private String hexiaoAuthData;
    /**
     * mdid
     */
    private Integer mdid;
    /**
     * showtj
     */
    private Boolean showtj;
    /**
     * 按钮审核权限
     */
    private String buttonAuthData;
    /**
     * 是否开启复杂密码0否1是
     */
    private Integer pwdComplex;
    /**
     * 是否开启数据加密
     */
    private Integer dataEncrypt;

}