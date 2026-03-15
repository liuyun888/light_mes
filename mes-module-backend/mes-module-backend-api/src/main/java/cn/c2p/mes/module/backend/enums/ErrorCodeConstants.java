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

    ErrorCode FILTER_SCHEME_NOT_EXISTS = new ErrorCode(8002, "筛选方案（APP端数据可见范围控制）不存在");
    ErrorCode NO_RULE_NOT_EXISTS = new ErrorCode(8002, "编号规则配置不存在");
    ErrorCode CUSTOM_FORM_ITEM_NOT_EXISTS = new ErrorCode(8002, "自定义表单明细（每行对应一个工单）不存在");
    ErrorCode CUSTOM_FORM_NOT_EXISTS = new ErrorCode(8002, "自定义表单单据（批量工单来源）不存在");
    ErrorCode CUSTOM_FORM_CONFIG_NOT_EXISTS = new ErrorCode(8002, "自定义表单配置（功能开关）不存在");
    ErrorCode RECORD_VALIDATE_RULE_NOT_EXISTS = new ErrorCode(8002, "报工表单提交校验规则不存在");
    ErrorCode CUSTOM_FIELD_NOT_EXISTS = new ErrorCode(8002, "自定义字段配置（各模块扩展字段定义）不存在");
    ErrorCode OPERATION_LOG_NOT_EXISTS = new ErrorCode(8002, "操作日志（工单/任务/报工/库存变更记录）不存在");
    ErrorCode STOCK_TRANSACTION_NOT_EXISTS = new ErrorCode(8003, "库存收发明细流水不存在");
    ErrorCode OUTBOUND_ITEM_NOT_EXISTS = new ErrorCode(8003, "出库单明细不存在");
    ErrorCode OUTBOUND_ORDER_NOT_EXISTS = new ErrorCode(8003, "出库单不存在");
    ErrorCode INBOUND_ITEM_NOT_EXISTS = new ErrorCode(8003, "入库单明细不存在");
    ErrorCode INBOUND_ORDER_NOT_EXISTS = new ErrorCode(8003, "入库单不存在");
    ErrorCode RECORD_NOT_EXISTS = new ErrorCode(8003, "报工记录不存在");
    ErrorCode CUSTOM_EVENT_NOT_EXISTS = new ErrorCode(8004, "自定义事件规则（自动化触发配置）不存在");
    ErrorCode TASK_NOT_EXISTS = new ErrorCode(8004, "工序任务（工单下每道工序对应一条记录）不存在");
    ErrorCode WORK_ORDER_NOT_EXISTS = new ErrorCode(8004, "生产工单不存在");
    ErrorCode USER_EXT_NOT_EXISTS = new ErrorCode(8004, "MES用户扩展信息（虚拟用户/权限覆盖）不存在");
    ErrorCode WAGE_CONFIG_NOT_EXISTS = new ErrorCode(8004, "绩效工资配置（工价明细）不存在");
    ErrorCode COLUMN_CONFIG_NOT_EXISTS = new ErrorCode(8004, "列配置（用户级别）不存在");
    ErrorCode WAGE_RULE_NOT_EXISTS = new ErrorCode(8004, "绩效工资匹配规则不存在");
    ErrorCode ROUTE_PROCEDURE_NOT_EXISTS = new ErrorCode(8004, "工艺路线-工序关联（有序）不存在");
    ErrorCode ROUTE_NOT_EXISTS = new ErrorCode(8005, "工艺路线不存在");
    ErrorCode DEFECT_ITEM_NOT_EXISTS = new ErrorCode(8005, "不良品项不存在");
    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(8005, "产品定义不存在");
    ErrorCode PROCEDURE_NOT_EXISTS = new ErrorCode(8006, "工序定义不存在");
    ErrorCode UNIT_NOT_EXISTS = new ErrorCode(8006, "计量单位不存在");

}

