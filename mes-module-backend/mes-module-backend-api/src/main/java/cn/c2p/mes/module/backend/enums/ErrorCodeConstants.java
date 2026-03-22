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
    ErrorCode RECORD_NOT_EXISTS = new ErrorCode(1_030_032_000, "报工记录不存在");
    ErrorCode RECORD_NO_PERMISSION = new ErrorCode(1_030_032_001, "无该工序报工权限");
    ErrorCode RECORD_QTY_REQUIRED = new ErrorCode(1_030_032_002, "良品数和不良品数至少填写一个");
    ErrorCode RECORD_TIME_INVALID = new ErrorCode(1_030_032_003, "报工结束时间必须晚于开始时间");
    ErrorCode RECORD_ALREADY_APPROVED = new ErrorCode(1_030_032_004, "报工已审批，不可编辑，请先取消审批");
    ErrorCode RECORD_ALREADY_PROCESSED = new ErrorCode(1_030_032_005, "报工已处理（已审批或已驳回）");
    ErrorCode TASK_ALREADY_FINISHED = new ErrorCode(1_030_032_006, "该工序任务已结束，无法继续报工");
    ErrorCode CUSTOM_EVENT_NOT_EXISTS = new ErrorCode(8004, "自定义事件规则（自动化触发配置）不存在");
    ErrorCode TASK_NOT_EXISTS = new ErrorCode(8004, "工序任务（工单下每道工序对应一条记录）不存在");
    ErrorCode TASK_HAS_RECORDS = new ErrorCode(1_030_031_001, "任务已有报工记录，请先删除报工后再删除任务");
    ErrorCode TASK_ASSIGN_NOT_ALLOWED = new ErrorCode(1_030_031_002, "工单非执行中状态，不允许分配任务");
    ErrorCode TASK_ASSIGN_USER_NO_PERMISSION = new ErrorCode(1_030_031_003, "用户[{}]无该工序报工权限，无法分配");
    ErrorCode WORK_ORDER_NOT_EXISTS = new ErrorCode(8004, "生产工单不存在");
    ErrorCode WORK_ORDER_NO_DUPLICATE = new ErrorCode(1_030_030_001, "工单编号已存在");
    ErrorCode WORK_ORDER_STATUS_ERROR = new ErrorCode(1_030_030_002, "工单状态不允许此操作");
    ErrorCode WORK_ORDER_DATE_INVALID = new ErrorCode(1_030_030_003, "计划结束时间不能早于计划开始时间");
    ErrorCode WORK_ORDER_RECALL_DENIED = new ErrorCode(1_030_030_004, "工单已有审批通过的报工，无法撤回");
    ErrorCode WORK_ORDER_NOT_STARTED_FOR_APP = new ErrorCode(1_030_030_005, "工单尚未开始，请联系管理员");
    ErrorCode WORK_ORDER_ENDED_FOR_APP = new ErrorCode(1_030_030_006, "工单已结束");
    ErrorCode WORK_ORDER_CANCELLED_FOR_APP = new ErrorCode(1_030_030_007, "工单已取消");
    ErrorCode USER_EXT_NOT_EXISTS = new ErrorCode(8004, "MES用户扩展信息（虚拟用户/权限覆盖）不存在");
    ErrorCode USER_VIRTUAL_NOT_LOGIN = new ErrorCode(1_030_001_001, "虚拟用户不可登录小程序");
    ErrorCode USER_PASSWORD_NOT_MATCH = new ErrorCode(1_030_001_002, "两次输入的新密码不一致");
    ErrorCode WAGE_CONFIG_NOT_EXISTS = new ErrorCode(1_030_021_000, "工价配置不存在");
    ErrorCode COLUMN_CONFIG_NOT_EXISTS = new ErrorCode(8004, "列配置（用户级别）不存在");
    ErrorCode WAGE_RULE_NOT_EXISTS = new ErrorCode(1_030_020_000, "绩效工资规则不存在");
    ErrorCode ROUTE_PROCEDURE_NOT_EXISTS = new ErrorCode(8004, "工艺路线-工序关联（有序）不存在");

    // ========== 基础数据模块 ==========
    // 单位
    ErrorCode UNIT_NOT_EXISTS = new ErrorCode(1_030_010_000, "单位不存在");
    ErrorCode UNIT_NAME_DUPLICATE = new ErrorCode(1_030_010_001, "单位名称已存在");
    ErrorCode UNIT_IN_USE = new ErrorCode(1_030_010_002, "单位已被产品使用，无法删除");

    // 产品
    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(1_030_011_000, "产品不存在");
    ErrorCode PRODUCT_CODE_DUPLICATE = new ErrorCode(1_030_011_001, "产品编号已存在");
    ErrorCode PRODUCT_CODE_NOT_ALLOW_UPDATE = new ErrorCode(1_030_011_002, "产品编号不允许修改");
    ErrorCode PRODUCT_IN_USE = new ErrorCode(1_030_011_003, "产品已被工单使用，无法删除");

    // 库存 / 入出库
    ErrorCode STOCK_NOT_ENOUGH = new ErrorCode(1_030_040_001, "库存不足，无法审核出库");
    ErrorCode STOCK_ORDER_STATUS_ERROR = new ErrorCode(1_030_040_002, "单据状态不允许此操作");
    ErrorCode INBOUND_ORDER_NO_DUPLICATE = new ErrorCode(1_030_040_003, "入库单编号已存在");
    ErrorCode OUTBOUND_ORDER_NO_DUPLICATE = new ErrorCode(1_030_040_004, "出库单编号已存在");
    ErrorCode STOCK_ORDER_ITEMS_EMPTY = new ErrorCode(1_030_040_005, "单据明细不能为空");
    ErrorCode STOCK_ORDER_ITEM_QTY_INVALID = new ErrorCode(1_030_040_006, "明细数量必须大于 0");

    // 不良品项
    ErrorCode DEFECT_ITEM_NOT_EXISTS = new ErrorCode(1_030_012_000, "不良品项不存在");
    ErrorCode DEFECT_ITEM_IN_USE = new ErrorCode(1_030_012_001, "不良品项已被工序引用，无法删除");

    // 工序
    ErrorCode PROCEDURE_NOT_EXISTS = new ErrorCode(1_030_013_000, "工序不存在");
    ErrorCode PROCEDURE_IN_USE_BY_ROUTE = new ErrorCode(1_030_013_001, "工序已被工艺路线引用，无法删除");
    ErrorCode PROCEDURE_IN_USE_BY_TASK = new ErrorCode(1_030_013_002, "工序已被执行中工单使用，无法删除");

    // 工艺路线
    ErrorCode ROUTE_NOT_EXISTS = new ErrorCode(1_030_014_000, "工艺路线不存在");
    ErrorCode ROUTE_IN_USE_BY_ORDER = new ErrorCode(1_030_014_001, "工艺路线已被工单引用，无法删除");
    ErrorCode ROUTE_IN_USE_BY_PRODUCT = new ErrorCode(1_030_014_002, "工艺路线已被产品设为默认路线");
    ErrorCode ROUTE_PROCEDURE_EMPTY = new ErrorCode(1_030_014_003, "工艺路线至少需要包含1道工序");

    // ========== 设备产量采集 ==========
    ErrorCode MES_DEVICE_NOT_EXISTS = new ErrorCode(1_030_050_000, "设备不存在");
    ErrorCode MES_DEVICE_CODE_DUPLICATE = new ErrorCode(1_030_050_001, "设备编号已存在");
    ErrorCode MES_DEVICE_POINT_NOT_EXISTS = new ErrorCode(1_030_050_002, "设备采集点不存在");
    ErrorCode MES_DEVICE_SHIFT_NOT_EXISTS = new ErrorCode(1_030_050_003, "设备班次配置不存在");
    ErrorCode MES_DEVICE_ALARM_NOT_EXISTS = new ErrorCode(1_030_050_004, "设备告警不存在");
    ErrorCode MES_DEVICE_BRIDGE_NOT_CONFIGURED = new ErrorCode(1_030_050_005, "未配置 Hsl Bridge 地址或设备IP");
    ErrorCode MES_DEVICE_SHIFT_NOT_ACTIVE = new ErrorCode(1_030_050_006, "班次非进行中，无法结束");
    ErrorCode MES_DEVICE_POINT_CODE_DUPLICATE = new ErrorCode(1_030_050_007, "该设备下采集点编号已存在");

    // ========== 绩效工资模块 ==========
    // 匹配规则
    ErrorCode WAGE_RULE_NOT_DRAFT = new ErrorCode(1_030_020_001, "只有草稿状态的绩效规则才能生效");
    ErrorCode WAGE_RULE_NOT_ACTIVE = new ErrorCode(1_030_020_002, "请先设置并生效绩效工资匹配规则");

    // 工价配置
    ErrorCode WAGE_CONFIG_DUPLICATE = new ErrorCode(1_030_021_001, "相同维度组合的工价配置已存在");

}

