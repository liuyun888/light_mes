package cn.c2p.mes.module.backend.common.aspect;

import cn.c2p.mes.module.backend.common.config.TableYearContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 动态表名 ThreadLocal 自动清理切面
 *
 * 这个切面的作用是自动清理 TableYearContext 中的 ThreadLocal 变量
 * 防止在 Web 请求结束后 ThreadLocal 没有被清理导致的内存泄漏问题
 *
 * 使用场景:
 * 在 Web 应用中,Tomcat 等容器使用线程池处理请求
 * 如果请求处理完毕后没有清理 ThreadLocal,下次该线程被复用时可能会读取到上次的脏数据
 *
 * 建议:
 * 1. 优先使用 TableYearContext.callInYear() 或 runInYear() 方法,它们会自动清理
 * 2. 这个切面作为保底措施,确保即使业务代码忘记清理,在请求结束时也会被清理
 *
 * @author your-name
 * @since 2025-10-29
 */
@Slf4j
@Aspect
@Component
@Order(1) // 设置较高优先级,确保在其他切面之后执行清理
public class TableYearContextAspect {

    /**
     * 定义切点: 拦截所有 Controller 层的方法
     * 在请求处理结束时自动清理 ThreadLocal
     *
     * 你可以根据项目实际情况调整切点表达式:
     * - 拦截特定包下的 Controller: execution(* cn.iocoder.yudao.module.backend.controller..*.*(..))
     * - 拦截所有 Service: execution(* cn.iocoder.yudao.module..service..*.*(..))
     * - 拦截带有特定注解的方法: @annotation(org.springframework.web.bind.annotation.RequestMapping)
     */
    @Pointcut("execution(* cn.iocoder.yudao.module.backend.controller..*.*(..))")
    public void controllerPointcut() {
        // 切点定义,无需实现
    }

    /**
     * 环绕通知: 在方法执行前后进行处理
     * 主要功能是在方法执行完毕后(无论成功还是异常)清理 ThreadLocal
     *
     * @param joinPoint 切点信息
     * @return 方法执行结果
     * @throws Throwable 方法执行过程中的异常
     */
    @Around("controllerPointcut()")
    public Object aroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名,用于日志记录
        String methodName = joinPoint.getSignature().toShortString();

        try {
            // 执行目标方法
            return joinPoint.proceed();

        } finally {
            // 无论方法执行成功还是抛出异常,都要清理 ThreadLocal
            // 这是最关键的一步,防止内存泄漏
            String year = TableYearContext.getYear();

            // 如果检测到有设置年份上下文,记录日志并清理
            if (year != null) {
                log.debug("方法 {} 执行完毕,清理年份上下文: {}", methodName, year);
                TableYearContext.clear();
            }
        }
    }

    /**
     * 另一种实现方式: 使用 @After 注解
     * 这种方式更简洁,但只在方法正常结束时执行
     * 如果方法抛出异常,@After 不会执行,因此推荐使用 @Around 配合 finally
     */
    // @After("controllerPointcut()")
    // public void afterAdvice(JoinPoint joinPoint) {
    //     TableYearContext.clear();
    // }
}