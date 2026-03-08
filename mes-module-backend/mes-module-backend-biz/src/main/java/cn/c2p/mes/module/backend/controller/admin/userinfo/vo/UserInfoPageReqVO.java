package cn.c2p.mes.module.backend.controller.admin.userinfo.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.c2p.mes.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.c2p.mes.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 轻MES-人员信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserInfoPageReqVO extends PageParam {

    @Schema(description = "小程序id", example = "15809")
    private String openId;

    @Schema(description = "手机号(登录账号)")
    private String mobile;

    @Schema(description = "真实姓名", example = "李四")
    private String realName;

    @Schema(description = "身份证号")
    private String idCardNumber;

    @Schema(description = "昵称", example = "张三")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "帐号状态: 0-正常, 1-禁用", example = "1")
    private Integer status;

    @Schema(description = "法大大客户ID (用于电子签)", example = "14545")
    private String fadadaCustomerId;

    @Schema(description = "银行卡号 (发薪用)")
    private String bankCardNo;

    @Schema(description = "所属银行名称", example = "张三")
    private String bankName;

    @Schema(description = "开户行支行名称")
    private String openBank;

    @Schema(description = "是否人脸实名认证通过")
    private Boolean isFaceVerified;

    @Schema(description = "人脸模型ID/图片地址(用于比对)", example = "26541")
    private String faceModelId;

    @Schema(description = "所属部门ID（关联 system_dept.id）")
    private Long deptId;

    @Schema(description = "签约状态：true=已签约(合同URL不为空)，false=未签约")
    private Boolean hasContract;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}