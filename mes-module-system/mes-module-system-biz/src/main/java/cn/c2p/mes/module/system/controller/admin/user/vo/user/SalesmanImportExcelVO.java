package cn.c2p.mes.module.system.controller.admin.user.vo.user;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false) // 设置 chain = false，避免用户导入有问题
public class SalesmanImportExcelVO {

    @ExcelProperty("登录名")
    private String loginName;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("身份证号")
    private String idCard;

    @ExcelProperty("手机号")
    private String mobileNumber;

    @ExcelProperty("开户行")
    private String bankName;

    @ExcelProperty("银行卡号")
    private String cardNumber;

    @ExcelProperty("归属机构")
    private String orgShortName;

    @ExcelProperty("是否组长")
    private String isGroup;

    @ExcelProperty("组长身份证号码")
    private String groupIdCard;

    @ExcelProperty("结佣额度")
    private BigDecimal amount;
}
