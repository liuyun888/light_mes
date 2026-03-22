package cn.c2p.mes.module.mes.service.device;

/**
 * 设备数据采集（PLC → 日志 → 产量增量 → 任务联动）
 */
public interface MesDeviceCollectService {

    /**
     * 采集单台设备全部启用采集点
     */
    void collectDevice(Long deviceId);

    /**
     * 采集租户内所有启用设备
     */
    void collectAllEnabledDevices();
}
