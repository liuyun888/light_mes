package cn.c2p.mes.module.backend.service.whitelist;

import java.util.*;
import jakarta.validation.*;
import cn.c2p.mes.module.backend.controller.admin.whitelist.vo.*;
import cn.c2p.mes.module.backend.dal.dataobject.whitelist.WhitelistDO;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.pojo.PageParam;

/**
 * ip白名单 Service 接口
 *
 * @author QQ
 */
public interface WhitelistService {

    /**
     * 创建ip白名单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWhitelist(@Valid WhitelistSaveReqVO createReqVO);

    /**
     * 更新ip白名单
     *
     * @param updateReqVO 更新信息
     */
    void updateWhitelist(@Valid WhitelistSaveReqVO updateReqVO);

    /**
     * 删除ip白名单
     *
     * @param id 编号
     */
    void deleteWhitelist(Long id);

    /**
     * 获得ip白名单
     *
     * @param id 编号
     * @return ip白名单
     */
    WhitelistDO getWhitelist(Long id);

    /**
     * 获得ip白名单分页
     *
     * @param pageReqVO 分页查询
     * @return ip白名单分页
     */
    PageResult<WhitelistDO> getWhitelistPage(WhitelistPageReqVO pageReqVO);

    String generateSecretKey(String ip);

    /**
     * 获取首页统计（轻MES业务数据）
     *
     * @return 首页统计 VO
     */
    IndexVO getWelcomeData();

}