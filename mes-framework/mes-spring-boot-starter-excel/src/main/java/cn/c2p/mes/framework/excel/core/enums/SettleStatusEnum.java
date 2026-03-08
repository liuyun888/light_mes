package cn.c2p.mes.framework.excel.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author A
 */

@Getter
@AllArgsConstructor
public enum SettleStatusEnum {
    ZERO("00", "新建"),
    ONE("01", "凭证待上传"),
    TWO("02", "凭证待审核"),
    THREE("03", "待结算"),
    FOUR("04", "待审核"),
    FIVE("05", "审核失败"),
    SIX("06", "已核准"),
    SEVEN("07", "结算完毕"),
    EIGHT("08", "待支付"),
    NINE("09", "已作废");

    private final String code;
    private final String desc;

    public static String getDescByCode(String code) {
        for (SettleStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status.getDesc();
            }
        }
        // 如果没有匹配到，返回默认值
        return code;
    }
}
