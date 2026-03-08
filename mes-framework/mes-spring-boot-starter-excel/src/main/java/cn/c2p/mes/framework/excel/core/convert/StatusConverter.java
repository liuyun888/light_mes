package cn.c2p.mes.framework.excel.core.convert;

import cn.c2p.mes.framework.excel.core.enums.BillStatusEnum;
import cn.c2p.mes.framework.excel.core.enums.ConfirmStatusEnum;
import cn.c2p.mes.framework.excel.core.enums.HandleStatusEnum;
import cn.c2p.mes.framework.excel.core.enums.SettleStatusEnum;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author A
 */
public class StatusConverter implements Converter<String> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public WriteCellData<String> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
//        // 转换枚举值为中文
//        return new WriteCellData<>(BillStatusEnum.getDescByCode(value));

        if (contentProperty == null || contentProperty.getField() == null) {
            // 不是 billStatus，不做转换
            return new WriteCellData<>(value);
        }

        if ("billStatus".equals(contentProperty.getField().getName())) {
            // 只转换 billStatus
            return new WriteCellData<>(BillStatusEnum.getDescByCode(value));
        }

        if ("handleStatus".equals(contentProperty.getField().getName())) {
            // 只转换 handleStatus
            return new WriteCellData<>(HandleStatusEnum.getDescByCode(Integer.valueOf(value)));
        }

        if ("confirmStatus".equals(contentProperty.getField().getName())) {
            // 只转换 confirmStatus
            return new WriteCellData<>(ConfirmStatusEnum.getDescByCode(value));
        }

        if ("settleStatus".equals(contentProperty.getField().getName())) {
            // 只转换 settleStatus
            return new WriteCellData<>(SettleStatusEnum.getDescByCode(value));
        }

        // 其他字段不做处理
        return new WriteCellData<>(value);
    }

}
