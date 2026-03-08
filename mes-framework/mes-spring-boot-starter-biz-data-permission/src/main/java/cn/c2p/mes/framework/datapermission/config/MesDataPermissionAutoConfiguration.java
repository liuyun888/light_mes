package cn.c2p.mes.framework.datapermission.config;

import cn.c2p.mes.framework.datapermission.core.aop.DataPermissionAnnotationAdvisor;
import cn.c2p.mes.framework.datapermission.core.db.DataPermissionRuleHandler;
import cn.c2p.mes.framework.datapermission.core.rule.DataPermissionRule;
import cn.c2p.mes.framework.datapermission.core.rule.DataPermissionRuleFactory;
import cn.c2p.mes.framework.datapermission.core.rule.DataPermissionRuleFactoryImpl;
import cn.c2p.mes.framework.mybatis.core.util.MyBatisUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import org.springframework.beans.factory.annotation.Qualifier;  // 修改：使用 Spring 的 Qualifier 注解
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 数据权限的自动配置类
 *
 * @author lyk
 */
@AutoConfiguration
public class MesDataPermissionAutoConfiguration {

    @Bean
    public DataPermissionRuleFactory dataPermissionRuleFactory(List<DataPermissionRule> rules) {
        return new DataPermissionRuleFactoryImpl(rules);
    }

    @Bean
    public DataPermissionRuleHandler dataPermissionRuleHandler(@Qualifier("mybatisPlusInterceptor") MybatisPlusInterceptor mybatisPlusInterceptor,
                                                               DataPermissionRuleFactory ruleFactory) {
        // 创建 DataPermissionInterceptor 拦截器
        DataPermissionRuleHandler handler = new DataPermissionRuleHandler(ruleFactory);
        DataPermissionInterceptor inner = new DataPermissionInterceptor(handler);
        // 添加到 interceptor 中
        // 需要加在首个，主要是为了在分页插件前面。这个是 MyBatis Plus 的规定
        MyBatisUtils.addInterceptor(mybatisPlusInterceptor, inner, 0);
        return handler;
    }

    @Bean
    public DataPermissionAnnotationAdvisor dataPermissionAnnotationAdvisor() {
        return new DataPermissionAnnotationAdvisor();
    }

}