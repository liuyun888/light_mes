package cn.c2p.mes.module.system.enums;

/**
 * System 操作日志枚举
 * 目的：统一管理，也减少 Service 里各种“复杂”字符串
 *
 * @author lyk
 */
public interface LogRecordConstants {

    // ======================= SYSTEM_USER 用户 =======================

    String SYSTEM_USER_TYPE = "SYSTEM 用户";
    String SYSTEM_USER_CREATE_SUB_TYPE = "创建用户";
    String SYSTEM_USER_CREATE_SUCCESS = "创建了用户【{{#user.nickname}}】";
    String SYSTEM_USER_UPDATE_SUB_TYPE = "更新用户";
    String SYSTEM_USER_UPDATE_SUCCESS = "更新了用户【{{#user.nickname}}】: {_DIFF{#updateReqVO}}";
    String SYSTEM_USER_DELETE_SUB_TYPE = "删除用户";
    String SYSTEM_USER_DELETE_SUCCESS = "删除了用户【{{#user.nickname}}】";
    String SYSTEM_USER_UPDATE_PASSWORD_SUB_TYPE = "重置用户密码";
    String SYSTEM_USER_UPDATE_PASSWORD_SUCCESS = "将用户【{{#user.nickname}}】的密码从【{{#user.password}}】重置为【{{#newPassword}}】";

    // ======================= SYSTEM_ROLE 角色 =======================

    String SYSTEM_ROLE_TYPE = "SYSTEM 角色";
    String SYSTEM_ROLE_CREATE_SUB_TYPE = "创建角色";
    String SYSTEM_ROLE_CREATE_SUCCESS = "创建了角色【{{#role.name}}】";
    String SYSTEM_ROLE_UPDATE_SUB_TYPE = "更新角色";
    String SYSTEM_ROLE_UPDATE_SUCCESS = "更新了角色【{{#role.name}}】: {_DIFF{#updateReqVO}}";
    String SYSTEM_ROLE_DELETE_SUB_TYPE = "删除角色";
    String SYSTEM_ROLE_DELETE_SUCCESS = "删除了角色【{{#role.name}}】";

    // ======================= backend_cx_bank_water_bill 银行流水 =======================

    String BANK_WATER_BILL = "银行流水";
    String BANK_WATER_BILL_CREATE = "创建银行流水";
    String BANK_WATER_BILL_CREATE_SUCCESS = "创建了银行流水【{{#cxBankWaterBill.reqNo}}】";
    String BANK_WATER_BILL_UPDATE = "更新银行流水";
    String BANK_WATER_BILL_UPDATE_SUCCESS = "更新了银行流水【{{#cxBankWaterBill.reqNo}}】: {_DIFF{#updateReqVO}}";
    String BANK_WATER_BILL_DELETE = "删除银行流水";
    String BANK_WATER_BILL_DELETE_SUCCESS = "删除了银行流水【{{#cxBankWaterBill.reqNo}}】";
    String BANK_WATER_BILL_OFFLINE = "线下支付一键成功";
    String BANK_WATER_BILL_OFFLINE_SUCCESS = "线下支付一键成功【{{#updateReqVO.ids}}】";
    String BANK_WATER_BILL_OFFLINE_BAD = "线下支付一键失败";
    String BANK_WATER_BILL_OFFLINE_BAD_SUCCESS = "线下支付一键失败【{{#updateReqVO.ids}}】";

    String BANK_WATER_BILL_UPDATE_CHANNEL = "更新支付渠道";
    String BANK_WATER_BILL_UPDATE_CHANNEL_SUCCESS = "更新支付渠道【{{#updateReqVO.ids}}】，渠道ID【{{#updateReqVO.channelId}}】";

    String BANK_WATER_BILL_CONFIRM = "银行流水审核";
    String BANK_WATER_BILL_CONFIRM_SUCCESS = "银行流水审核【{{#updateReqVO.ids}}】，审核状态 【{{#updateReqVO.confirmStatus}}】";

    // ======================= backend_whitelist ip白名单 =======================

    String IP_WHITE_LIST = "ip白名单";
    String IP_WHITE_LIST_CREATE = "创建ip白名单";
    String IP_WHITE_LIST_CREATE_SUCCESS = "创建了ip白名单【{{#createReqVO.ip}}】";
    String IP_WHITE_LIST_UPDATE = "更新ip白名单";
    String IP_WHITE_LIST_UPDATE_SUCCESS = "更新了ip白名单【{{#updateReqVO.ip}}】: {_DIFF{#updateReqVO}}";
    String IP_WHITE_LIST_DELETE = "删除ip白名单";
    String IP_WHITE_LIST_DELETE_SUCCESS = "删除了ip白名单【{{#id}}】";
}
