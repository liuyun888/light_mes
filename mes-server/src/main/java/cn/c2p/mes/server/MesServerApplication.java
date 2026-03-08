package cn.c2p.mes.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目的启动类
 * @author lyk
 */
@SuppressWarnings("SpringComponentScan") // 忽略 IDEA 无法识别 ${mes.info.base-package}
@SpringBootApplication(scanBasePackages = {"${mes.info.base-package}.server", "${mes.info.base-package}.module"})
public class MesServerApplication {

    public static void main(String[] args) {

        SpringApplication.run(MesServerApplication.class, args);
    }

}
