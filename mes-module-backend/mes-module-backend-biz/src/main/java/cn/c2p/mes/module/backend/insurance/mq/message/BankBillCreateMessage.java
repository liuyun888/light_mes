package cn.c2p.mes.module.backend.insurance.mq.message;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BankBillCreateMessage {
    /** 业务单号 (幂等Key) */
    private String businessNo;

    /**
     * 机构ID
     */
    private Long orgId;
    /**
     * 收款人名称
     */
    private String payeeName;
    /**
     * 收款账号
     */
    private String payeeAccount;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 金额
     */
    private BigDecimal amount;
    /**
     * 备注
     */
    private String remark;
    /**
     * 业务类型
     */
    private String billType;
    /**
     * 付款凭证号（必填，用于标识同一批次，长度[1,200]）
     */
    private String payNumber;
    /**
     * 手机号（单笔超过5000元时必填）
     */
    private String mobileNumber;
}