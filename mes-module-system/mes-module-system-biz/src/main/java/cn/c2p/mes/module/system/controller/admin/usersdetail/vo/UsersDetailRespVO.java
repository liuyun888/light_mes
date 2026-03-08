package cn.c2p.mes.module.system.controller.admin.usersdetail.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 保服管理员 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UsersDetailRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "835")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "aid", example = "5965")
    @ExcelProperty("aid")
    private Integer aid;

    @Schema(description = "bid", example = "6226")
    @ExcelProperty("bid")
    private Integer bid;

    @Schema(description = "登录名称")
    @ExcelProperty("登录名称")
    private String un;

    @Schema(description = "pwd")
    @ExcelProperty("pwd")
    private String pwd;

    @Schema(description = "ip")
    @ExcelProperty("ip")
    private String ip;

    @Schema(description = "logintime")
    @ExcelProperty("logintime")
    private LocalDateTime logintime;

    @Schema(description = "status", example = "1")
    @ExcelProperty("status")
    private Boolean status;

    @Schema(description = "remark", example = "你说的对")
    @ExcelProperty("remark")
    private String remark;

    @Schema(description = "1 所有权限 0 选择权限", example = "1")
    @ExcelProperty("1 所有权限 0 选择权限")
    private Boolean authType;

    @Schema(description = "auth_data")
    @ExcelProperty("auth_data")
    private String authData;

    @Schema(description = "wxauth_data")
    @ExcelProperty("wxauth_data")
    private String wxauthData;

    @Schema(description = "notice_auth_data")
    @ExcelProperty("notice_auth_data")
    private String noticeAuthData;

    @Schema(description = "isadmin")
    @ExcelProperty("isadmin")
    private Boolean isadmin;

    @Schema(description = "hexiao_auth_data")
    @ExcelProperty("hexiao_auth_data")
    private String hexiaoAuthData;

    @Schema(description = "mdid", example = "23112")
    @ExcelProperty("mdid")
    private Integer mdid;

    @Schema(description = "tmpl_orderconfirm")
    @ExcelProperty("tmpl_orderconfirm")
    private Boolean tmplOrderconfirm;

    @Schema(description = "tmpl_orderpay")
    @ExcelProperty("tmpl_orderpay")
    private Boolean tmplOrderpay;

    @Schema(description = "tmpl_ordershouhuo")
    @ExcelProperty("tmpl_ordershouhuo")
    private Boolean tmplOrdershouhuo;

    @Schema(description = "tmpl_ordertui")
    @ExcelProperty("tmpl_ordertui")
    private Boolean tmplOrdertui;

    @Schema(description = "tmpl_recharge")
    @ExcelProperty("tmpl_recharge")
    private Boolean tmplRecharge;

    @Schema(description = "tmpl_withdraw")
    @ExcelProperty("tmpl_withdraw")
    private Boolean tmplWithdraw;

    @Schema(description = "tmpl_formsub")
    @ExcelProperty("tmpl_formsub")
    private Boolean tmplFormsub;

    @Schema(description = "tmpl_kehuzixun")
    @ExcelProperty("tmpl_kehuzixun")
    private Boolean tmplKehuzixun;

    @Schema(description = "tmpl_restaurant_booking")
    @ExcelProperty("tmpl_restaurant_booking")
    private Boolean tmplRestaurantBooking;

    @Schema(description = "showtj")
    @ExcelProperty("showtj")
    private Boolean showtj;

    @Schema(description = "mid", example = "17386")
    @ExcelProperty("mid")
    private Integer mid;

    @Schema(description = "random_str")
    @ExcelProperty("random_str")
    private String randomStr;

    @Schema(description = "tmpl_uplv")
    @ExcelProperty("tmpl_uplv")
    private Boolean tmplUplv;

    @Schema(description = "groupid", example = "28268")
    @ExcelProperty("groupid")
    private Integer groupid;

    @Schema(description = "哪个管理员添加的", example = "5285")
    @ExcelProperty("哪个管理员添加的")
    private Integer addid;

    @Schema(description = "机构ID", example = "18436")
    @ExcelProperty("机构ID")
    private String orgId;

    @Schema(description = "昵称", example = "王五")
    @ExcelProperty("昵称")
    private String nickname;

    @Schema(description = "真实姓名", example = "赵六")
    @ExcelProperty("真实姓名")
    private String username;

    @Schema(description = "是否停用")
    @ExcelProperty("是否停用")
    private String isNotused;

    @Schema(description = "session_id", example = "27051")
    @ExcelProperty("session_id")
    private String sessionId;

    @Schema(description = "是否更改过密码0否 1是")
    @ExcelProperty("是否更改过密码0否 1是")
    private Boolean changePassword;

    @Schema(description = "身份证号")
    @ExcelProperty("身份证号")
    private String idCard;

    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String mobileNumber;

    @Schema(description = "是否是部门组长")
    @ExcelProperty("是否是部门组长")
    private String isLeader;

    @Schema(description = "是否审核")
    @ExcelProperty("是否审核")
    private Boolean isConfirm;

    @Schema(description = "审核人id")
    @ExcelProperty("审核人id")
    private Integer confirmAdmin;

    @Schema(description = "confirm_time")
    @ExcelProperty("confirm_time")
    private LocalDateTime confirmTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}