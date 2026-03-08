package cn.c2p.mes.module.backend.service.whitelist;

import cn.c2p.mes.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.c2p.mes.module.backend.common.config.TableYearContext;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.service.dept.DeptService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mzt.logapi.starter.annotation.LogRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import cn.c2p.mes.module.backend.controller.admin.whitelist.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.whitelist.WhitelistDO;
import cn.c2p.mes.module.backend.dal.dataobject.worktask.WorkTaskDO;
import cn.c2p.mes.module.backend.dal.dataobject.workorder.WorkOrderDO;
import cn.c2p.mes.module.backend.dal.dataobject.commissionflow.CommissionFlowDO;
import cn.c2p.mes.module.backend.dal.dataobject.userinfo.UserInfoDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.object.BeanUtils;

import cn.c2p.mes.module.backend.dal.mysql.whitelist.WhitelistMapper;
import cn.c2p.mes.module.backend.dal.mysql.worktask.WorkTaskMapper;
import cn.c2p.mes.module.backend.dal.mysql.workorder.WorkOrderMapper;
import cn.c2p.mes.module.backend.dal.mysql.commissionflow.CommissionFlowMapper;
import cn.c2p.mes.module.backend.dal.mysql.userinfo.UserInfoMapper;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.module.backend.enums.ErrorCodeConstants.*;
import static cn.c2p.mes.module.system.enums.LogRecordConstants.*;

/**
 * ip白名单 Service 实现类
 *
 * @author QQ
 */
@Service
@Validated
@Slf4j
public class WhitelistServiceImpl implements WhitelistService {

    /** 订单状态：待审核 */
    private static final int ORDER_STATUS_PENDING_AUDIT = 2;
    /** 佣金状态：发放成功 */
    private static final int COMMISSION_STATUS_SUCCESS = 2;

    @Resource
    private DeptService deptService;
    @Resource
    private WhitelistMapper whitelistMapper;
    @Resource
    private WorkTaskMapper workTaskMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private CommissionFlowMapper commissionFlowMapper;
    @Resource
    private UserInfoMapper userInfoMapper;

    // 盐值，用于加密
    private static final String SALT = "C3LYzSV948591";


    @Override
    @LogRecord(type = IP_WHITE_LIST, subType = IP_WHITE_LIST_CREATE, bizNo = "{{#createReqVO.id}}",
            success = IP_WHITE_LIST_CREATE_SUCCESS)
    public Long createWhitelist(WhitelistSaveReqVO createReqVO) {
        // 插入
        WhitelistDO whitelist = BeanUtils.toBean(createReqVO, WhitelistDO.class);

        // 使用ip和salt生成secret_key
        String secretKey = generateSecretKey(whitelist.getIp());
        whitelist.setSecretKey(secretKey);

        whitelistMapper.insert(whitelist);
        // 返回
        createReqVO.setId(whitelist.getId());
        return whitelist.getId();
    }

    @Override
    @LogRecord(type = IP_WHITE_LIST, subType = IP_WHITE_LIST_UPDATE, bizNo = "{{#updateReqVO.id}}",
            success = IP_WHITE_LIST_UPDATE_SUCCESS)
    public void updateWhitelist(WhitelistSaveReqVO updateReqVO) {
        // 校验存在
        validateWhitelistExists(updateReqVO.getId());
        // 更新
        WhitelistDO updateObj = BeanUtils.toBean(updateReqVO, WhitelistDO.class);
        // 使用ip和salt生成secret_key
        String secretKey = generateSecretKey(updateObj.getIp());
        updateObj.setSecretKey(secretKey);


        whitelistMapper.updateById(updateObj);
    }

    @Override
    @LogRecord(type = IP_WHITE_LIST, subType = IP_WHITE_LIST_DELETE, bizNo = "{{#id}}",
            success = IP_WHITE_LIST_DELETE_SUCCESS)
    public void deleteWhitelist(Long id) {
        // 校验存在
        validateWhitelistExists(id);
        // 删除
        whitelistMapper.deleteById(id);
    }

    private void validateWhitelistExists(Long id) {
        if (whitelistMapper.selectById(id) == null) {
            throw exception(WHITELIST_NOT_EXISTS);
        }
    }


    @Override
    public WhitelistDO getWhitelist(Long id) {
        return whitelistMapper.selectById(id);
    }

    @Override
    public PageResult<WhitelistDO> getWhitelistPage(WhitelistPageReqVO pageReqVO) {
        return whitelistMapper.selectPage(pageReqVO);
    }


    /**
     * 生成secret_key的方法
     *
     * @param ip 请求的IP地址
     * @return 生成的密钥
     */
    @Override
    public String generateSecretKey(String ip) {
        try {
            // 拼接ip和salt
            String toHash = ip + WhitelistServiceImpl.SALT;

            // 使用SHA-1进行加密
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] sha1Bytes = sha1.digest(toHash.getBytes());

            // 使用Base64编码
            String base64Encoded = Base64.getEncoder().encodeToString(sha1Bytes);

            // 使用MD5进行加密
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md5.digest(base64Encoded.getBytes());

            // 转换为16进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : md5Bytes) {
                sb.append(String.format("%02x", b));
            }

            // 返回最终生成的密钥
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return e.getMessage();
        }
    }

    @Override
    public IndexVO getWelcomeData() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime last30Start = today.minusDays(30).atStartOfDay();

        IndexVO vo = new IndexVO();
        vo.setRemainAmount(BigDecimal.ZERO);

        // 任务统计
        vo.setTaskCount(workTaskMapper.selectCount());
        vo.setTaskYesterday(workTaskMapper.selectCount(new LambdaQueryWrapperX<WorkTaskDO>()
                .ge(WorkTaskDO::getCreateTime, yesterdayStart).lt(WorkTaskDO::getCreateTime, todayStart)));
        vo.setTaskMonth(workTaskMapper.selectCount(new LambdaQueryWrapperX<WorkTaskDO>()
                .ge(WorkTaskDO::getCreateTime, monthStart)));

        // 订单统计
        vo.setOrderCount(workOrderMapper.selectCount());
        vo.setOrderYesterday(workOrderMapper.selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .ge(WorkOrderDO::getCreateTime, yesterdayStart).lt(WorkOrderDO::getCreateTime, todayStart)));
        vo.setOrderMonth(workOrderMapper.selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .ge(WorkOrderDO::getCreateTime, monthStart)));

        // 待审核订单（状态=2）
        vo.setPendingAuditCount(workOrderMapper.selectCount(WorkOrderDO::getStatus, ORDER_STATUS_PENDING_AUDIT));
        vo.setPendingAuditYesterday(workOrderMapper.selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getStatus, ORDER_STATUS_PENDING_AUDIT)
                .ge(WorkOrderDO::getCreateTime, yesterdayStart).lt(WorkOrderDO::getCreateTime, todayStart)));
        vo.setPendingAuditMonth(workOrderMapper.selectCount(new LambdaQueryWrapperX<WorkOrderDO>()
                .eq(WorkOrderDO::getStatus, ORDER_STATUS_PENDING_AUDIT)
                .ge(WorkOrderDO::getCreateTime, monthStart)));

        // 已签约人数（人员表中合同编号 contractNo 不为空）
        vo.setSignedContractCount(userInfoMapper.selectCount(new LambdaQueryWrapperX<UserInfoDO>()
                .isNotNull(UserInfoDO::getContractNo).ne(UserInfoDO::getContractNo, "")));
        vo.setSignedContractYesterday(0L);
        vo.setSignedContractMonth(0L);

        // 结算金额（已发放，状态=2）：总、昨日、本月
        String yesterdayStartStr = yesterdayStart.format(fmt);
        String yesterdayEndStr = todayStart.format(fmt);
        String monthStartStr = monthStart.format(fmt);
        String nowStr = LocalDateTime.now().format(fmt);
        BigDecimal commissionY = commissionFlowMapper.sumRealAmountByStatusAndDateRange(COMMISSION_STATUS_SUCCESS, yesterdayStartStr, yesterdayEndStr);
        BigDecimal commissionM = commissionFlowMapper.sumRealAmountByStatusAndDateRange(COMMISSION_STATUS_SUCCESS, monthStartStr, nowStr);
        vo.setCommissionYesterday(commissionY != null ? commissionY : BigDecimal.ZERO);
        vo.setCommissionMonth(commissionM != null ? commissionM : BigDecimal.ZERO);
        BigDecimal commissionTotal = commissionFlowMapper.sumRealAmountByStatusAndDateRange(COMMISSION_STATUS_SUCCESS, "1970-01-01 00:00:00", nowStr);
        vo.setCommissionTotal(commissionTotal != null ? commissionTotal : BigDecimal.ZERO);

        // 员工/用户数
        vo.setUserCount(userInfoMapper.selectCount());
        vo.setUserYesterday(userInfoMapper.selectCount(new LambdaQueryWrapperX<UserInfoDO>()
                .ge(UserInfoDO::getCreateTime, yesterdayStart).lt(UserInfoDO::getCreateTime, todayStart)));
        vo.setUserMonth(userInfoMapper.selectCount(new LambdaQueryWrapperX<UserInfoDO>()
                .ge(UserInfoDO::getCreateTime, monthStart)));

        // 最近30天订单趋势（折线图）
        String startStr = last30Start.format(fmt);
        String endStr = LocalDateTime.now().format(fmt);
        List<UserDateCountVO> orderDateList = workOrderMapper.selectOrderCountByDateRange(startStr, endStr);
        int cumulative = 0;
        for (UserDateCountVO item : orderDateList) {
            cumulative += (item.getCount() != null ? item.getCount() : 0);
            item.setCumulativeCount(cumulative);
        }
        vo.setOrderDateCountVOList(orderDateList);

        return vo;
    }

}