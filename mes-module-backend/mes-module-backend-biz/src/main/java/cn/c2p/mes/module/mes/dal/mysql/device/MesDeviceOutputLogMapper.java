package cn.c2p.mes.module.mes.dal.mysql.device;

import cn.c2p.mes.framework.mybatis.core.mapper.BaseMapperX;
import cn.c2p.mes.module.mes.dal.dataobject.device.MesDeviceOutputLogDO;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputDateAggDTO;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputHourAggDTO;
import cn.c2p.mes.module.mes.dal.mysql.device.dto.MesDeviceOutputProcedureAggDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MesDeviceOutputLogMapper extends BaseMapperX<MesDeviceOutputLogDO> {

    @Select("""
            SELECT COALESCE(SUM(increment_qty), 0) FROM mes_device_output_log
            WHERE deleted = 0 AND device_id = #{deviceId} AND work_date = #{workDate}
              AND procedure_id = #{procedureId} AND collect_success = 1
            """)
    BigDecimal sumIncrementQty(@Param("deviceId") Long deviceId,
                              @Param("workDate") LocalDate workDate,
                              @Param("procedureId") Long procedureId);

    @Select("""
            SELECT COALESCE(SUM(increment_qty), 0) FROM mes_device_output_log
            WHERE deleted = 0 AND device_id = #{deviceId} AND work_date = #{workDate} AND collect_success = 1
            """)
    BigDecimal sumIncrementByDeviceAndDate(@Param("deviceId") Long deviceId, @Param("workDate") LocalDate workDate);

    @Select("""
            <script>
            SELECT HOUR(collect_time) AS hourOfDay, COALESCE(SUM(increment_qty), 0) AS qty
            FROM mes_device_output_log
            WHERE deleted = 0 AND device_id = #{deviceId} AND work_date = #{workDate} AND collect_success = 1
            <if test="procedureId != null">AND procedure_id = #{procedureId}</if>
            GROUP BY HOUR(collect_time)
            ORDER BY HOUR(collect_time)
            </script>
            """)
    List<MesDeviceOutputHourAggDTO> selectSumIncrementGroupByHour(@Param("deviceId") Long deviceId,
                                                                  @Param("workDate") LocalDate workDate,
                                                                  @Param("procedureId") Long procedureId);

    @Select("""
            SELECT procedure_id AS procedureId,
                   MAX(procedure_name) AS procedureName,
                   COUNT(DISTINCT device_id) AS deviceCount,
                   COALESCE(SUM(increment_qty), 0) AS actualQty
            FROM mes_device_output_log
            WHERE deleted = 0 AND work_date = #{workDate} AND collect_success = 1
            GROUP BY procedure_id
            ORDER BY actualQty DESC
            """)
    List<MesDeviceOutputProcedureAggDTO> selectSumIncrementGroupByProcedure(@Param("workDate") LocalDate workDate);

    @Select("""
            SELECT work_date AS workDate, COALESCE(SUM(increment_qty), 0) AS actualQty
            FROM mes_device_output_log
            WHERE deleted = 0 AND device_id = #{deviceId} AND procedure_id = #{procedureId}
              AND work_date &gt;= #{startDate} AND work_date &lt;= #{endDate} AND collect_success = 1
            GROUP BY work_date
            ORDER BY work_date
            """)
    List<MesDeviceOutputDateAggDTO> selectSumIncrementGroupByWorkDate(@Param("deviceId") Long deviceId,
                                                                      @Param("procedureId") Long procedureId,
                                                                      @Param("startDate") LocalDate startDate,
                                                                      @Param("endDate") LocalDate endDate);
}
