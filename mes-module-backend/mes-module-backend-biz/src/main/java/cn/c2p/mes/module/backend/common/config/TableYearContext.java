package cn.c2p.mes.module.backend.common.config;

/**
 * 表年份上下文管理器
 * 使用 ThreadLocal 在整个请求链路中传递年份信息
 * 确保同一个请求线程中的所有数据库操作使用相同的分表年份
 *
 * 支持嵌套调用,类似Spring事务传播机制,嵌套时使用最外层设置的年份
 *
 * @author your-name
 * @since 2025-10-29
 */
public class TableYearContext {

    /**
     * ThreadLocal 存储当前线程的年份信息
     * 使用 ThreadLocal 可以保证线程安全,不同请求之间互不影响
     */
    private static final ThreadLocal<String> YEAR_CONTEXT = new ThreadLocal<>();

    /**
     * ThreadLocal 存储嵌套深度
     * 用于支持嵌套调用,确保只有最外层调用才清除上下文
     */
    private static final ThreadLocal<Integer> NESTING_LEVEL = ThreadLocal.withInitial(() -> 0);

    /**
     * 设置当前线程的年份
     * 通常在 Service 层调用,在执行数据库操作前设置
     *
     * @param year 年份,格式: 2025, 2026 等
     */
    public static void setYear(String year) {
        YEAR_CONTEXT.set(year);
    }

    /**
     * 设置当前线程的年份(整型参数重载)
     *
     * @param year 年份整数,如 2025
     */
    public static void setYear(Integer year) {
        if (year != null) {
            YEAR_CONTEXT.set(String.valueOf(year));
        }
    }

    /**
     * 获取当前线程的年份
     *
     * @return 年份字符串,如果未设置则返回 null
     */
    public static String getYear() {
        return YEAR_CONTEXT.get();
    }

    /**
     * 清除当前线程的年份信息
     * 非常重要:在请求结束时必须调用此方法清理 ThreadLocal
     * 防止内存泄漏和线程池复用时的数据污染
     *
     * 建议在 finally 块或使用 AOP 切面统一清理
     */
    public static void clear() {
        YEAR_CONTEXT.remove();
        NESTING_LEVEL.remove();
    }

    /**
     * 在指定年份上下文中执行操作(推荐使用此方法)
     * 支持嵌套调用,嵌套时使用最外层的年份(类似事务传播的REQUIRED)
     *
     * 执行流程:
     * 1. 如果已有上下文(嵌套调用),忽略传入的year,使用已存在的year
     * 2. 如果没有上下文(最外层调用),设置新的year
     * 3. 执行完成后,只有最外层调用才会清理上下文
     *
     * @param year 年份
     * @param runnable 需要执行的操作
     *
     * 使用示例:
     * TableYearContext.runInYear("2024", () -> {
     *     // 最外层,使用2024年表
     *     mapper.select(...);
     *
     *     // 嵌套调用,忽略2025参数,仍使用2024年表
     *     TableYearContext.runInYear("2025", () -> {
     *         mapper.select(...);  // 使用2024年表,不是2025
     *     });
     *
     *     // 外层上下文仍然有效,继续使用2024年表
     *     mapper.update(...);
     * });
     */
    public static void runInYear(String year, Runnable runnable) {
        // 获取当前嵌套层级
        int currentLevel = NESTING_LEVEL.get();
        String existingYear = YEAR_CONTEXT.get();
        boolean isOutermost = (currentLevel == 0);

        try {
            // 增加嵌套层级
            NESTING_LEVEL.set(currentLevel + 1);

            // 只有最外层或没有设置年份时才设置新年份
            if (isOutermost) {
                setYear(year);
            }
            // 如果是嵌套调用但年份不一致,记录警告日志
            else if (existingYear != null && !existingYear.equals(year)) {
                // 可以选择记录日志或抛出警告
                // log.warn("嵌套调用年份不一致: 外层={}, 内层={}, 使用外层年份", existingYear, year);
            }

            runnable.run();
        } finally {
            // 减少嵌套层级
            int newLevel = NESTING_LEVEL.get() - 1;
            NESTING_LEVEL.set(newLevel);

            // 只有最外层调用才清除上下文
            if (newLevel == 0) {
                clear();
            }
        }
    }

    /**
     * 在指定年份上下文中执行操作并返回结果(推荐使用此方法)
     * 支持嵌套调用,嵌套时使用最外层的年份(类似事务传播的REQUIRED)
     *
     * @param year 年份
     * @param supplier 需要执行的操作(带返回值)
     * @param <T> 返回值类型
     * @return 操作的返回结果
     *
     * 使用示例:
     * List<User> users = TableYearContext.callInYear("2024", () -> {
     *     // 最外层,使用2024年表
     *     List<User> list1 = mapper.selectList(...);
     *
     *     // 嵌套调用,忽略2025参数,仍使用2024年表
     *     List<User> list2 = TableYearContext.callInYear("2025", () -> {
     *         return mapper.selectList(...);  // 使用2024年表
     *     });
     *
     *     return list1;
     * });
     */
    public static <T> T callInYear(String year, java.util.function.Supplier<T> supplier) {
        // 获取当前嵌套层级
        int currentLevel = NESTING_LEVEL.get();
        String existingYear = YEAR_CONTEXT.get();
        boolean isOutermost = (currentLevel == 0);

        try {
            // 增加嵌套层级
            NESTING_LEVEL.set(currentLevel + 1);

            // 只有最外层或没有设置年份时才设置新年份
            if (isOutermost) {
                setYear(year);
            }
            // 如果是嵌套调用但年份不一致,记录警告日志
            else if (existingYear != null && !existingYear.equals(year)) {
                // 可以选择记录日志或抛出警告
                // log.warn("嵌套调用年份不一致: 外层={}, 内层={}, 使用外层年份", existingYear, year);
            }

            return supplier.get();
        } finally {
            // 减少嵌套层级
            int newLevel = NESTING_LEVEL.get() - 1;
            NESTING_LEVEL.set(newLevel);

            // 只有最外层调用才清除上下文
            if (newLevel == 0) {
                clear();
            }
        }
    }
}