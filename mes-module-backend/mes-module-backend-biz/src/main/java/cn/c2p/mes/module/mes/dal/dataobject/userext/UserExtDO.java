package cn.c2p.mes.module.mes.dal.dataobject.userext;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * MES用户扩展信息（虚拟用户/权限覆盖） DO
 *
 * @author QQ
 */
@TableName("mes_user_ext")
@KeySequence("mes_user_ext_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserExtDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 关联 system_user.id
     */
    private Long userId;
    /**
     * 是否虚拟用户：0否 1是（虚拟用户不可登录）
     */
    private Boolean isVirtual;
    /**
     * 小程序端权限JSON Array<String>（覆盖角色权限）
     */
    private String appPermissions;
    /**
     * Web端权限JSON Array<String>（覆盖角色权限）
     */
    private String webPermissions;

}