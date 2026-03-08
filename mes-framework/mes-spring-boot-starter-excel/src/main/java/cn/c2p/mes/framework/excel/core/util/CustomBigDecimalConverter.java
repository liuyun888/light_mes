package cn.c2p.mes.framework.excel.core.util;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

import java.math.BigDecimal;

/**
 * 自定义BigDecimal转换器，处理可能的数字格式问题
 */
public class CustomBigDecimalConverter implements Converter<BigDecimal> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return BigDecimal.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public BigDecimal convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (cellData == null || cellData.getStringValue() == null) {
            return null;
        }

        String value = cellData.getStringValue();

        if (StrUtil.isEmpty(value)) {
            return null;
        }

        // 移除可能的千位分隔符和百分号
        String cleanValue = value.replace(",", "").replace("%", "");
        try {
            return new BigDecimal(cleanValue);
        } catch (NumberFormatException e) {
            // 处理特殊格式
            if (cleanValue.contains("元")) {
                return new BigDecimal(cleanValue.replace("元", "").trim());
            }
            return null;
        }
    }

    @Override
    public WriteCellData<?> convertToExcelData(BigDecimal value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (value == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(value.toString());
    }
}