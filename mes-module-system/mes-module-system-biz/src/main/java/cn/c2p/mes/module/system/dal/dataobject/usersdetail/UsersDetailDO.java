package cn.c2p.mes.module.system.dal.dataobject.usersdetail;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.c2p.mes.framework.mybatis.core.dataobject.BaseDO;

/**
 * 保服管理员 DO
 *
 * @author QQ
 */
@TableName("system_users_detail")
@KeySequence("system_users_detail_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsersDetailDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * aid
     */
    private Integer aid;
    /**
     * bid
     */
    private Integer bid;
    /**
     * 登录名称
     */
    private String un;
    /**
     * pwd
     */
    private String pwd;
    /**
     * ip
     */
    private String ip;
    /**
     * logintime
     */
    private LocalDateTime logintime;
    /**
     * status
     */
    private Boolean status;
    /**
     * remark
     */
    private String remark;
    /**
     * 1 所有权限 0 选择权限
     */
    private Boolean authType;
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
     * isadmin
     */
    private Boolean isadmin;
    /**
     * hexiao_auth_data
     */
    private String hexiaoAuthData;
    /**
     * mdid
     */
    private Integer mdid;
    /**
     * tmpl_orderconfirm
     */
    private Boolean tmplOrderconfirm;
    /**
     * tmpl_orderpay
     */
    private Boolean tmplOrderpay;
    /**
     * tmpl_ordershouhuo
     */
    private Boolean tmplOrdershouhuo;
    /**
     * tmpl_ordertui
     */
    private Boolean tmplOrdertui;
    /**
     * tmpl_recharge
     */
    private Boolean tmplRecharge;
    /**
     * tmpl_withdraw
     */
    private Boolean tmplWithdraw;
    /**
     * tmpl_formsub
     */
    private Boolean tmplFormsub;
    /**
     * tmpl_kehuzixun
     */
    private Boolean tmplKehuzixun;
    /**
     * tmpl_restaurant_booking
     */
    private Boolean tmplRestaurantBooking;
    /**
     * showtj
     */
    private Boolean showtj;
    /**
     * mid
     */
    private Integer mid;
    /**
     * random_str
     */
    private String randomStr;
    /**
     * tmpl_uplv
     */
    private Boolean tmplUplv;
    /**
     * groupid
     */
    private Integer groupid;
    /**
     * 哪个管理员添加的
     */
    private Integer addid;
    /**
     * 机构ID
     */
    private String orgId;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 真实姓名
     */
    private String username;
    /**
     * 是否停用
     */
    private String isNotused;
    /**
     * session_id
     */
    private String sessionId;
    /**
     * 是否更改过密码0否 1是
     */
    private Boolean changePassword;
    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 手机号
     */
    private String mobileNumber;
    /**
     * 是否是部门组长
     */
    private String isLeader;
    /**
     * 是否审核
     */
    private Boolean isConfirm;
    /**
     * 审核人id
     */
    private Integer confirmAdmin;
    /**
     * confirm_time
     */
    private LocalDateTime confirmTime;

}