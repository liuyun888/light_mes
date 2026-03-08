package cn.c2p.mes.module.backend.common.annotation;


import java.lang.annotation.*;

/**
 * @author A
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IpWhitelistCheck {
    /**
     * 注解描述（可选）
     */
    String value() default "IP 白名单校验";
}

