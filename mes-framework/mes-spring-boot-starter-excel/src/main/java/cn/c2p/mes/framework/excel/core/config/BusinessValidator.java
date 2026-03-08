package cn.c2p.mes.framework.excel.core.config;

import java.util.List;

/**
 * 业务验证器接口
 */
@FunctionalInterface
public interface BusinessValidator<T> {
    /**
     * 验证业务规则
     * @param item 待验证项
     * @param errors 错误信息收集器
     */
    void validate(T item, List<String> errors);
}
