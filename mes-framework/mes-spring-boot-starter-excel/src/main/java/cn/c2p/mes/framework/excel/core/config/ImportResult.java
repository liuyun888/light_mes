package cn.c2p.mes.framework.excel.core.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Excel 导入结果
 *
 * @param <T> 导入数据的类型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResult<T> {

    /**
     * 创建成功的导入结果
     *
     * @param successList 成功的数据列表
     * @param <T> 数据类型
     * @return 导入结果
     */
    public static <T> ImportResult<T> success(List<T> successList) {
        return ImportResult.<T>builder()
                .successList(successList)
                .successCount(successList.size())
                .failureCount(0)
                .build();
    }

    /**
     * 创建部分成功的导入结果
     *
     * @param successList 成功的数据列表
     * @param failureList 失败的数据列表
     * @param errorMessageList 错误信息列表
     * @param <T> 数据类型
     * @return 导入结果
     */
    public static <T> ImportResult<T> partial(List<T> successList, List<T> failureList, List<String> errorMessageList) {
        return ImportResult.<T>builder()
                .successList(successList)
                .failureList(failureList)
                .errorMessageList(errorMessageList)
                .successCount(successList.size())
                .failureCount(failureList.size())
                .build();
    }

    /** 成功导入的条数 */
    private Integer successCount;

    /** 失败的条数 */
    private Integer failureCount;

    /** 成功的数据列表 */
    private List<T> successList;

    /** 失败的数据列表 */
    private List<T> failureList;

    /** 导入失败的原因列表 */
    private List<String> errorMessageList;

    /**
     * 判断是否存在失败的数据
     *
     * @return 是否有失败的数据
     */
    public boolean hasFailure() {
        return failureCount != null && failureCount > 0;
    }

    /**
     * 获取导入的总条数
     *
     * @return 总条数
     */
    public int getTotalCount() {
        return (successCount != null ? successCount : 0) + (failureCount != null ? failureCount : 0);
    }
}
