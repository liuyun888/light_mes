package cn.c2p.mes.module.backend.dal.dataobject.adminuserdept;

import cn.c2p.mes.framework.tenant.core.db.TenantBaseDO;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户部门关系 DO
 *
 * @author QQ
 */
@TableName("backend_admin_user_dept")
@KeySequence("backend_admin_user_dept_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDeptDO extends TenantBaseDO {

    /**
     * id
     */
    @TableId
    private Integer id;
    /**
     * userId
     */
    private Integer userId;
    /**
     * deptId
     */
    private Integer deptId;

}