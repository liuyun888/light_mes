package cn.c2p.mes.module.backend.dal.dataobject.userinfo;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;
import cn.c2p.mes.framework.mybatis.core.type.EncryptTypeHandler;

/**
 * 轻MES-人员信息 DO
 *
 * @author QQ
 */
@TableName(value = "backend_user_info", autoResultMap = true)
@KeySequence("backend_user_info_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库,可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDO extends BaseDO {

    /**
     * 用户ID
     */
    @TableId
    private Long id;
    /**
     * 小程序id
     */
    private String openId;
    /**
     * 手机号(登录账号) - 加密存储
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String mobile;
    /**
     * 真实姓名 - 加密存储
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String realName;
    /**
     * 身份证号 - 加密存储
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String idCardNumber;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 帐号状态: 0-正常, 1-禁用
     */
    private Integer status;
    /**
     * 法大大客户ID (用于电子签)
     */
    private String fadadaCustomerId;
    /**
     * 银行卡号 (发薪用) - 加密存储
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String bankCardNo;
    /**
     * 所属银行名称
     */
    private String bankName;
    /**
     * 开户行支行名称
     */
    private String openBank;
    /**
     * 是否人脸实名认证通过
     */
    private Boolean isFaceVerified;
    /**
     * 人脸模型ID/图片地址(用于比对)
     */
    private String faceModelId;
    /**
     * 合同文件URL（S3存储地址）
     */
    private String contractUrl;
    /**
     * 合同编号（电子签章平台）
     */
    private String contractNo;
    /**
     * 所属部门ID（关联 system_dept.id，用于任务大厅过滤）
     */
    private Long deptId;

}