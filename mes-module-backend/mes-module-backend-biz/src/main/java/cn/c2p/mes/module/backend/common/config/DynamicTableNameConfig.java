package cn.c2p.mes.module.backend.common.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 动态表名配置类
 * 实现按创建日期所属年份进行分表
 *
 * @author lyk
 * @since 2025-10-29
 */
@Slf4j
@Configuration
public class DynamicTableNameConfig {

    /**
     * 需要进行动态分表的表名集合
     * 这些表将根据年份后缀进行分表
     */
    private static final Set<String> DYNAMIC_TABLES = new HashSet<>();

    static {
        // 初始化需要分表的表名列表
        DYNAMIC_TABLES.add("backend_cx_bank_water_bill");
        DYNAMIC_TABLES.add("backend_cx_cost_policy");
        DYNAMIC_TABLES.add("backend_cx_car_policy");
        DYNAMIC_TABLES.add("backend_cx_bank_water_bill_log");
        log.info("========== 动态分表配置初始化 ==========");
        log.info("需要分表的表: {}", DYNAMIC_TABLES);
    }

    /**
     * 注入框架提供的 MybatisPlusInterceptor
     */
    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;

    /**
     * 在 Spring 初始化完成后,将动态表名拦截器添加到框架的拦截器中
     *
     * *** 关键修复说明 ***
     * 使用反射修改内部列表,将动态表名拦截器插入到第一个位置
     */
    @PostConstruct
    public void addDynamicTableNameInterceptor() {
        log.debug("========== 开始配置动态表名拦截器 ==========");

        // 创建动态表名内部拦截器
        DynamicTableNameInnerInterceptor dynamicTableNameInnerInterceptor = new DynamicTableNameInnerInterceptor();

        // 设置表名处理器
        dynamicTableNameInnerInterceptor.setTableNameHandler((sql, tableName) -> {
            log.debug("========== 动态表名拦截器被触发 ==========");
            log.debug("原始SQL: {}", sql);
            log.debug("原始表名: {}", tableName);

            // 判断当前表是否需要进行动态分表
            if (!DYNAMIC_TABLES.contains(tableName)) {
                log.debug("表 {} 不在动态表列表中,返回原表名", tableName);
                return tableName;
            }

            // 从 ThreadLocal 中获取当前请求的年份信息
            String year = TableYearContext.getYear();
            log.debug("从ThreadLocal获取年份: {}", year);

            // 如果没有设置年份,使用当前年份
            if (year == null || year.isEmpty()) {
                year = String.valueOf(java.time.Year.now().getValue());
                log.warn("未设置年份,使用当前年份: {}", year);
            }

            // 返回带年份后缀的表名
            String dynamicTableName = tableName + "_" + year;
            log.debug("★★★ 动态表名转换: {} -> {} ★★★", tableName, dynamicTableName);

            return dynamicTableName;
        });

        try {
            // 获取原有拦截器列表
            List<InnerInterceptor> oldInterceptors = mybatisPlusInterceptor.getInterceptors();

            log.debug("当前已有拦截器数量: {}", oldInterceptors.size());
            for (int i = 0; i < oldInterceptors.size(); i++) {
                log.debug("拦截器[{}]: {}", i, oldInterceptors.get(i).getClass().getSimpleName());
            }

            // *** 关键修复: 使用反射修改内部列表 ***
            // 因为 getInterceptors() 返回的是不可修改列表,所以需要反射修改内部字段
            Field interceptorsField = MybatisPlusInterceptor.class.getDeclaredField("interceptors");
            interceptorsField.setAccessible(true);

            // 创建新的可修改列表
            List<InnerInterceptor> newInterceptors = new ArrayList<>();

            // 先添加动态表名拦截器(第一个位置)
            newInterceptors.add(dynamicTableNameInnerInterceptor);

            // 再添加原有的所有拦截器
            newInterceptors.addAll(oldInterceptors);

            // 通过反射设置回去
            interceptorsField.set(mybatisPlusInterceptor, newInterceptors);

            log.debug("★★★ 动态表名拦截器已通过反射添加到第一个位置 ★★★");
            log.debug("最终拦截器数量: {}", mybatisPlusInterceptor.getInterceptors().size());

            // 再次打印确认顺序
            List<InnerInterceptor> finalInterceptors = mybatisPlusInterceptor.getInterceptors();
            for (int i = 0; i < finalInterceptors.size(); i++) {
                log.debug("最终拦截器[{}]: {}", i, finalInterceptors.get(i).getClass().getSimpleName());
            }

        } catch (Exception e) {
            log.error("通过反射添加动态表名拦截器失败,降级使用普通添加方式", e);
            // 如果反射失败,降级到原来的方式(添加到末尾)
            mybatisPlusInterceptor.addInnerInterceptor(dynamicTableNameInnerInterceptor);
            log.warn("已使用普通方式添加拦截器到末尾,可能无法正确拦截");
        }

        log.debug("========== 动态表名拦截器配置结束 ==========");
    }
}