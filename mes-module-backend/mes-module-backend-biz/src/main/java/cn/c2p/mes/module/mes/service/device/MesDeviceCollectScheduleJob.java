package cn.c2p.mes.module.mes.service.device;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 设备轮询采集（可用 XXL-Job 改为调用 {@link MesDeviceCollectService#collectAllEnabledDevices()}）
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "mes.device.collect", name = "enabled", havingValue = "true")
public class MesDeviceCollectScheduleJob {

    @Resource
    private MesDeviceCollectService mesDeviceCollectService;

    @Scheduled(fixedDelayString = "${mes.device.collect.fixed-delay-ms:5000}")
    public void collectAll() {
        try {
            mesDeviceCollectService.collectAllEnabledDevices();
        } catch (Exception e) {
            log.warn("[DeviceCollectJob] {}", e.getMessage());
        }
    }
}
