package cn.c2p.mes.framework.excel.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author A
 */

@Getter
@AllArgsConstructor
public enum HandleStatusEnum {
    ZERO(0, "未处理"),
    ONE(1, "处理中"),
    TWO(2, "处理成功"),
    THREE(3, "处理失败"),

    FOUR(4, "处理超时"),

    SIX(6, "处理成功"),

    EIGHT(8, "处理成功"),

    NINE(9, "处理失败");


    private final Integer code;
    private final String desc;

    public static String getDescByCode(Integer code) {
        for (HandleStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status.getDesc();
            }
        }
        // 如果没有匹配到，返回默认值
        return String.valueOf(code);
    }
}
