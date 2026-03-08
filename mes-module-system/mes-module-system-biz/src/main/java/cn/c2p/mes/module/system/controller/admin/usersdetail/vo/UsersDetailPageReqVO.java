package cn.c2p.mes.module.system.controller.admin.usersdetail.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 保服管理员分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UsersDetailPageReqVO extends PageParam {

    @Schema(description = "aid", example = "5965")
    private Integer aid;

    @Schema(description = "bid", example = "6226")
    private Integer bid;

    @Schema(description = "登录名称")
    private String un;

    @Schema(description = "pwd")
    private String pwd;

    @Schema(description = "ip")
    private String ip;

    @Schema(description = "logintime")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] logintime;

    @Schema(description = "status", example = "1")
    private Boolean status;

    @Schema(description = "remark", example = "你说的对")
    private String remark;

    @Schema(description = "1 所有权限 0 选择权限", example = "1")
    private Boolean authType;

    @Schema(description = "auth_data")
    private String authData;

    @Schema(description = "wxauth_data")
    private String wxauthData;

    @Schema(description = "notice_auth_data")
    private String noticeAuthData;

    @Schema(description = "isadmin")
    private Boolean isadmin;

    @Schema(description = "hexiao_auth_data")
    private String hexiaoAuthData;

    @Schema(description = "mdid", example = "23112")
    private Integer mdid;

    @Schema(description = "tmpl_orderconfirm")
    private Boolean tmplOrderconfirm;

    @Schema(description = "tmpl_orderpay")
    private Boolean tmplOrderpay;

    @Schema(description = "tmpl_ordershouhuo")
    private Boolean tmplOrdershouhuo;

    @Schema(description = "tmpl_ordertui")
    private Boolean tmplOrdertui;

    @Schema(description = "tmpl_recharge")
    private Boolean tmplRecharge;

    @Schema(description = "tmpl_withdraw")
    private Boolean tmplWithdraw;

    @Schema(description = "tmpl_formsub")
    private Boolean tmplFormsub;

    @Schema(description = "tmpl_kehuzixun")
    private Boolean tmplKehuzixun;

    @Schema(description = "tmpl_restaurant_booking")
    private Boolean tmplRestaurantBooking;

    @Schema(description = "showtj")
    private Boolean showtj;

    @Schema(description = "mid", example = "17386")
    private Integer mid;

    @Schema(description = "random_str")
    private String randomStr;

    @Schema(description = "tmpl_uplv")
    private Boolean tmplUplv;

    @Schema(description = "groupid", example = "28268")
    private Integer groupid;

    @Schema(description = "哪个管理员添加的", example = "5285")
    private Integer addid;

    @Schema(description = "机构ID", example = "18436")
    private String orgId;

    @Schema(description = "昵称", example = "王五")
    private String nickname;

    @Schema(description = "真实姓名", example = "赵六")
    private String username;

    @Schema(description = "是否停用")
    private String isNotused;

    @Schema(description = "session_id", example = "27051")
    private String sessionId;

    @Schema(description = "是否更改过密码0否 1是")
    private Boolean changePassword;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "手机号")
    private String mobileNumber;

    @Schema(description = "是否是部门组长")
    private String isLeader;

    @Schema(description = "是否审核")
    private Boolean isConfirm;

    @Schema(description = "审核人id")
    private Integer confirmAdmin;

    @Schema(description = "confirm_time")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] confirmTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}