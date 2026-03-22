package cn.c2p.mes.module.mes.service.device.client;

import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceDO;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDevicePointDO;
import cn.c2p.mes.module.mes.enums.device.ProtocolTypeEnum;
import cn.c2p.mes.module.mes.service.device.vo.DeviceReadResultVO;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.MES_DEVICE_BRIDGE_NOT_CONFIGURED;

/**
 * HslCommunication HTTP Bridge 客户端（与《11 设备产量采集》§3.2 对齐）
 */
@Slf4j
@Component
public class HslCommunicationBridgeClient {

    @Resource
    private RestTemplate restTemplate;
    @Resource
    private ObjectMapper objectMapper;

    public DeviceReadResultVO readPoint(MesDeviceDO device, MesDevicePointDO point) {
        DeviceReadResultVO r = new DeviceReadResultVO();
        r.setPointId(point.getId());
        if (StrUtil.isBlank(device.getHslBridgeUrl()) || StrUtil.isBlank(device.getIpAddress())) {
            r.setSuccess(false);
            r.setErrorMsg("Bridge 或设备 IP 未配置");
            return r;
        }
        try {
            int port = device.getPort() != null ? device.getPort() : ProtocolTypeEnum.defaultPortOf(device.getProtocolType());
            int slave = device.getSlaveId() != null ? device.getSlaveId() : 1;
            String base = device.getHslBridgeUrl().trim();
            if (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            String uri = UriComponentsBuilder.fromUriString(base + "/api/read")
                    .queryParam("protocol", device.getProtocolType())
                    .queryParam("ip", device.getIpAddress())
                    .queryParam("port", port)
                    .queryParam("slaveId", slave)
                    .queryParam("address", point.getAddress())
                    .queryParam("type", point.getDataType() != null ? point.getDataType() : "INT32")
                    .encode(StandardCharsets.UTF_8)
                    .build()
                    .toUriString();

            int timeout = device.getConnectTimeout() != null ? device.getConnectTimeout() : 3000;
            String body = restTemplate.getForObject(uri, String.class);
            JsonNode json = objectMapper.readTree(body);
            if (json.path("success").asBoolean(false)) {
                String raw = json.path("value").asText();
                r.setRawValue(raw);
                r.setEngValue(applyScale(raw, point));
                r.setSuccess(true);
            } else {
                r.setSuccess(false);
                r.setErrorMsg(json.path("message").asText("Bridge 返回失败"));
            }
        } catch (Exception e) {
            log.warn("[HslBridge] read fail device={} point={} : {}", device.getCode(), point.getPointCode(), e.getMessage());
            r.setSuccess(false);
            r.setErrorMsg(e.getMessage());
        }
        return r;
    }

    public List<DeviceReadResultVO> readAllPoints(MesDeviceDO device, List<MesDevicePointDO> points) {
        List<DeviceReadResultVO> list = new ArrayList<>();
        for (MesDevicePointDO p : points) {
            if (Boolean.FALSE.equals(p.getEnabled())) {
                continue;
            }
            list.add(readPoint(device, p));
        }
        return list;
    }

    public boolean testConnection(MesDeviceDO device) {
        if (StrUtil.isBlank(device.getHslBridgeUrl()) || StrUtil.isBlank(device.getIpAddress())) {
            throw exception(MES_DEVICE_BRIDGE_NOT_CONFIGURED);
        }
        try {
            int port = device.getPort() != null ? device.getPort() : ProtocolTypeEnum.defaultPortOf(device.getProtocolType());
            String base = device.getHslBridgeUrl().trim();
            if (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            String uri = UriComponentsBuilder.fromUriString(base + "/api/ping")
                    .queryParam("protocol", device.getProtocolType())
                    .queryParam("ip", device.getIpAddress())
                    .queryParam("port", port)
                    .encode(StandardCharsets.UTF_8)
                    .build()
                    .toUriString();
            String body = restTemplate.getForObject(uri, String.class);
            JsonNode json = objectMapper.readTree(body);
            return json.path("success").asBoolean(false);
        } catch (Exception e) {
            log.warn("[HslBridge] ping fail device={} : {}", device.getCode(), e.getMessage());
            return false;
        }
    }

    private static String applyScale(String rawValue, MesDevicePointDO point) {
        if (StrUtil.isBlank(rawValue)) {
            return rawValue;
        }
        String dt = point.getDataType() != null ? point.getDataType() : "INT32";
        if ("BOOL".equalsIgnoreCase(dt) || "STRING".equalsIgnoreCase(dt)) {
            return rawValue;
        }
        try {
            BigDecimal raw = new BigDecimal(rawValue.trim());
            BigDecimal factor = point.getScaleFactor() != null ? point.getScaleFactor() : BigDecimal.ONE;
            BigDecimal offset = point.getScaleOffset() != null ? point.getScaleOffset() : BigDecimal.ZERO;
            return raw.multiply(factor).add(offset).stripTrailingZeros().toPlainString();
        } catch (Exception e) {
            return rawValue;
        }
    }
}
