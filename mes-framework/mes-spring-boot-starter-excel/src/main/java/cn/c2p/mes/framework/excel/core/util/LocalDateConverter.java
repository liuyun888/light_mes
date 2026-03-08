package cn.c2p.mes.framework.excel.core.util;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LocalDateConverter implements Converter<LocalDate> {
    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Map<String, DateTimeFormatter> FORMATTER_CACHE = new HashMap<>();

    static {
        FORMATTER_CACHE.put("yyyy-MM-dd", DEFAULT_FORMATTER);
        FORMATTER_CACHE.put("yyyy/MM/dd", DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        FORMATTER_CACHE.put("yyyyMMdd", DateTimeFormatter.ofPattern("yyyyMMdd"));
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return LocalDate.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public LocalDate convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (cellData == null || cellData.getStringValue() == null) {
            return null;
        }

        String value = cellData.getStringValue();

        if (StrUtil.isEmpty(value)) {
            return null;
        }

        // 检测日期格式并使用适当的转换器
        try {
            if (value.contains("-")) {
                return LocalDate.parse(value, FORMATTER_CACHE.get("yyyy-MM-dd"));
            } else if (value.contains("/")) {
                return LocalDate.parse(value, FORMATTER_CACHE.get("yyyy/MM/dd"));
            } else {
                return LocalDate.parse(value, FORMATTER_CACHE.get("yyyyMMdd"));
            }
        } catch (Exception e) {
            // 尝试其他格式
            try {
                return LocalDate.parse(value, DEFAULT_FORMATTER);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    @Override
    public WriteCellData<?> convertToExcelData(LocalDate value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        if (value == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(value.format(DEFAULT_FORMATTER));
    }
}