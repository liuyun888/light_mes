package cn.c2p.mes.module.backend.insurance.bank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 调用保服创建银行流水接口的结果（用于记录 API 日志）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBankBillResult {
    /** 请求 URL */
    private String url;
    /** 请求头（JSON） */
    private String requestHeaders;
    /** 请求报文 */
    private String requestBody;
    /** 响应报文 */
    private String responseBody;
}
