package cn.c2p.mes.module.system.service.dept;

import cn.c2p.mes.framework.common.util.collection.CollectionUtils;
import cn.c2p.mes.module.system.controller.admin.dept.vo.dept.*;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;

import java.math.BigDecimal;
import java.util.*;

/**
 * 部门 Service 接口
 *
 * @author lyk
 */
public interface DeptService {

    /**
     * 创建部门
     *
     * @param createReqVO 部门信息
     * @return 部门编号
     */
    Long createDept(DeptSaveReqVO createReqVO);

    /**
     * 更新部门
     *
     * @param updateReqVO 部门信息
     */
    void updateDept(DeptSaveReqVO updateReqVO);

    /**
     * 删除部门
     *
     * @param id 部门编号
     */
    void deleteDept(Long id);

    /**
     * 获得部门信息
     *
     * @param id 部门编号
     * @return 部门信息
     */
    DeptDO getDept(Long id);

    /**
     * 获得部门信息数组
     *
     * @param ids 部门编号数组
     * @return 部门信息数组
     */
    List<DeptDO> getDeptList(Collection<Long> ids);

    /**
     * 筛选部门列表
     *
     * @param reqVO 筛选条件请求 VO
     * @return 部门列表
     */
    List<DeptDO> getDeptList(DeptListReqVO reqVO);

    /**
     * 获得指定编号的部门 Map
     *
     * @param ids 部门编号数组
     * @return 部门 Map
     */
    default Map<Long, DeptDO> getDeptMap(Collection<Long> ids) {
        List<DeptDO> list = getDeptList(ids);
        return CollectionUtils.convertMap(list, DeptDO::getId);
    }

    /**
     * 获得指定部门的所有子部门
     *
     * @param id 部门编号
     * @return 子部门列表
     */
    default List<DeptDO> getChildDeptList(Long id) {
        return getChildDeptList(Collections.singleton(id));
    }

    /**
     * 获得指定部门的所有子部门
     *
     * @param ids 部门编号数组
     * @return 子部门列表
     */
    List<DeptDO> getChildDeptList(Collection<Long> ids);

    /**
     * 获得指定领导者的部门列表
     *
     * @param id 领导者编号
     * @return 部门列表
     */
    List<DeptDO> getDeptListByLeaderUserId(Long id);

    /**
     * 获得所有子部门，从缓存中
     *
     * @param id 父部门编号
     * @return 子部门列表
     */
    Set<Long> getChildDeptIdListFromCache(Long id);

    /**
     * 校验部门们是否有效。如下情况，视为无效：
     * 1. 部门编号不存在
     * 2. 部门被禁用
     *
     * @param ids 角色编号数组
     */
    void validateDeptList(Collection<Long> ids);

    /**
     * 获取部门编号
     * @return
     */
    String getDeptCode();

    /**
     * 根据简称获取部门
     * @param orgShortName
     * @return
     */
    DeptDO getByShortName(String orgShortName);

    boolean examineOrganizationInstitutionalBalance(Long deptId, BigDecimal confirmAmount);

    boolean examineOrganizationCreditBalance(Long deptId, BigDecimal confirmAmount);

    void createDeptSon(DeptSonSaveReqVO createReqVO);

    void updateDeptSon(DeptSonSaveReqVO updateReqVO);

    String generateAppSecret(Long id);

    DeptDO getUserDept();

    List<DeptDO> getCurrentDeptList();

    List<DeptDO> getCurrentDeptLevelList();

    String repaymentToSecondOrganization(Long id);

    /**
     * 修改机构状态
     *
     * @param id 机构编号
     * @param status 机构状态
     */
    void updateDeptStatus(Long id, Integer status);

    void updateMonthLimit(DeptLimitVO deptLimitVO);

    DeptLimitVO getMonthLimit(Long id);

    /**
     * 更新部门余额（增量更新）
     *
     * @param deptId 部门ID
     * @param balanceChange 余额变化量（正数为增加，负数为减少）
     * @return 是否更新成功
     */
    boolean updateDeptBalanceAtomic(Long deptId, BigDecimal balanceChange);

    public List<Long> getAllDescendantDeptIds(Long orgId);

    DeptNameVO getDeptName(String url);
}
