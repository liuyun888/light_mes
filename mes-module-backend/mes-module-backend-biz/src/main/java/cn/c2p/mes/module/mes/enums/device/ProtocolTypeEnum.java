package cn.c2p.mes.module.mes.enums.device;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备通信协议（与 HslCommunication Bridge 约定一致）
 */
@Getter
@AllArgsConstructor
public enum ProtocolTypeEnum {

    MODBUS_TCP("MODBUS_TCP", "Modbus TCP", 502),
    MODBUS_RTU_OVER_TCP("MODBUS_RTU_OVER_TCP", "Modbus RTU over TCP", 502),
    SIEMENS_S7("SIEMENS_S7", "西门子 S7", 102),
    SIEMENS_FETCH_WRITE("SIEMENS_FETCH_WRITE", "西门子 Fetch/Write", 2000),
    MELSEC_MC("MELSEC_MC", "三菱 MC", 5000),
    MELSEC_A1E("MELSEC_A1E", "三菱 A1E", 5000),
    OMRON_FINS_TCP("OMRON_FINS_TCP", "欧姆龙 FINS TCP", 9600),
    OMRON_FINS_UDP("OMRON_FINS_UDP", "欧姆龙 FINS UDP", 9600),
    ALLEN_BRADLEY_EIP("ALLEN_BRADLEY_EIP", "罗克韦尔 EIP", 44818),
    DELTA_TCP("DELTA_TCP", "台达 TCP", 502),
    XINJ_TCP("XINJ_TCP", "信捷 TCP", 502),
    BECKHOFF_ADS("BECKHOFF_ADS", "倍福 ADS", 851),
    FANUC_CNC("FANUC_CNC", "发那科 CNC", 8193),
    PANASONIC_MEWTOCOL("PANASONIC_MEWTOCOL", "松下 Mewtocol", 9094),
    OPC_UA("OPC_UA", "OPC UA", 4840);

    private final String value;
    private final String label;
    private final int defaultPort;

    public static int defaultPortOf(String protocol) {
        if (protocol == null) {
            return 502;
        }
        for (ProtocolTypeEnum e : values()) {
            if (e.value.equals(protocol)) {
                return e.defaultPort;
            }
        }
        return 502;
    }
}
