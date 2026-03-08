package cn.c2p.mes.framework.excel.core.config;

import java.util.List;

/**
 * 字段验证器接口
 */
@FunctionalInterface
public interface FieldValidator<T> {
    /**
     * 验证字段
     * @param item 待验证项
     * @param errors 错误信息收集器
     */
    void validate(T item, List<String> errors);
}
