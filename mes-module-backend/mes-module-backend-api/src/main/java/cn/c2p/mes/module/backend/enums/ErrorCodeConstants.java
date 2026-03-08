package cn.c2p.mes.module.backend.enums;

import cn.c2p.mes.framework.common.exception.ErrorCode;


/**
 * @author liuyk
 */
public interface ErrorCodeConstants {

    // ========== 用户、权限 ==========
    ErrorCode ADMIN_USER_DEPT_NOT_EXISTS = new ErrorCode(2002, "用户部门关系不存在");
    ErrorCode ADMIN_USER_GROUP_NOT_EXISTS = new ErrorCode(2003, "保服管理员分组不存在");
    ErrorCode ADMIN_BANKINFO_NOT_EXISTS = new ErrorCode(2004, "系统用户银行卡管理不存在");
    ErrorCode WHITELIST_NOT_EXISTS = new ErrorCode(2005, "ip白名单不存在");
    ErrorCode DEPTMENT_NOT_EXISTS = new ErrorCode(2006, "机构不存在");
    ErrorCode DISPLAY_COLUMNS_NOT_EXISTS = new ErrorCode(2007, "用户显示列设置不存在");

    // ========= 消息通知 ==========
    ErrorCode ADMIN_NOTICE_NOT_EXISTS = new ErrorCode(5000, "消息通知不存在");


    ErrorCode ADMIN_ERROR = new ErrorCode(6008, "权限不足,请联系管理员(ip)");


    // ===========  文件上传  ====================
    ErrorCode ADMIN_UPLOAD_NOT_EXISTS = new ErrorCode(8001, "文件上传不存在");
    ErrorCode ADMIN_UPLOAD_GROUP_NOT_EXISTS = new ErrorCode(8002, "文件上传分组不存在");

    ErrorCode COMMISSION_FLOW_NOT_EXISTS = new ErrorCode(8002, "轻MES-佣金流水不存在");
    ErrorCode COMMISSION_FLOW_STATUS_NOT_PENDING = new ErrorCode(8010, "仅待同步状态的流水可同步保服");
    ErrorCode COMMISSION_FLOW_USER_BANK_INCOMPLETE = new ErrorCode(8011, "用户银行卡信息不完整，无法同步保服");
    ErrorCode OPERATION_LOG_NOT_EXISTS = new ErrorCode(8002, "轻MES-业务操作日志不存在");
    ErrorCode TAX_CONFIG_NOT_EXISTS = new ErrorCode(8002, "轻MES-个税配置不存在");
    ErrorCode USER_INFO_NOT_EXISTS = new ErrorCode(8002, "轻MES-人员信息不存在");
    ErrorCode WORK_CONTRACT_NOT_EXISTS = new ErrorCode(8002, "轻MES-电子合同不存在");
    ErrorCode WORK_ORDER_NOT_EXISTS = new ErrorCode(8002, "轻MES-任务订单不存在");
    ErrorCode WORK_ORDER_STATUS_NOT_PENDING_AUDIT = new ErrorCode(8004, "仅待审核状态的工单可确认");
    ErrorCode WORK_TASK_NOT_EXISTS = new ErrorCode(8002, "轻MES-任务不存在");
    ErrorCode WORK_TASK_STATUS_NOT_DRAFT = new ErrorCode(8003, "仅草稿状态任务可审核");

    // ========== 会员端登录 ==========
    ErrorCode WECHAT_LOGIN_OPENID_EMPTY = new ErrorCode(9001, "微信登录获取 openid 失败");
    ErrorCode WECHAT_PHONE_EMPTY = new ErrorCode(9002, "手机号快捷验证获取手机号失败");
    ErrorCode MEMBER_TOKEN_INVALID = new ErrorCode(9003, "登录已过期，请重新登录");

    // ========== 会员端实名认证 ==========
    ErrorCode MOBILE_ALREADY_VERIFIED = new ErrorCode(9010, "该手机号已被其他用户实名认证使用，请更换手机号");
    ErrorCode ID_CARD_ALREADY_VERIFIED = new ErrorCode(9011, "该身份证号已被其他用户实名认证使用，请更换身份证号");

    // ========== 会员端任务认领 ==========
    ErrorCode TASK_NOT_SIGNED = new ErrorCode(9020, "请先完成签约后再领取任务");
    ErrorCode TASK_ALREADY_RECEIVED = new ErrorCode(9021, "您已领取过该任务");
    ErrorCode TASK_FULL = new ErrorCode(9022, "该任务已被领完");
    ErrorCode TASK_CANNOT_RECEIVE = new ErrorCode(9023, "任务已结束或不存在，无法领取");
    ErrorCode TASK_NO_DEPT = new ErrorCode(9024, "您尚未分配所属部门，无法领取任务，请联系管理员");
    ErrorCode TASK_DEPT_MISMATCH = new ErrorCode(9025, "您只能领取本部门的任务");
    ErrorCode WORK_ORDER_NOT_PENDING_EXECUTE = new ErrorCode(9026, "该工单不是待执行状态，无法去完成");
}

