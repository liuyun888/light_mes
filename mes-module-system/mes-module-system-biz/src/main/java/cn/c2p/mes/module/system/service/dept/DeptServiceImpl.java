package cn.c2p.mes.module.system.service.dept;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.exception.ServiceException;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.datapermission.core.annotation.DataPermission;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.module.system.controller.admin.dept.vo.dept.*;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import cn.c2p.mes.module.system.dal.mysql.dept.DeptMapper;
import cn.c2p.mes.module.system.dal.mysql.user.AdminUserMapper;
import cn.c2p.mes.module.system.dal.redis.RedisKeyConstants;
import cn.c2p.mes.module.system.service.dict.DictDataService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;
import static cn.c2p.mes.module.system.enums.ErrorCodeConstants.*;

/**
 * 部门 Service 实现类
 *
 * @author lyk
 */
@Service
@Validated
@Slf4j
public class DeptServiceImpl implements DeptService {
    @Resource
    private AdminUserMapper userMapper;
    @Resource
    private DeptMapper deptMapper;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private DictDataService dictDataService;

    private static final String DEPT_CODE_LOCK_KEY = "dept_code_lock";
    private static final String DEPT_CODE_PREFIX = "G4";
    private static final int DEPT_CODE_DIGITS = 6;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "dept:children:";
    // 新增:递归缓存前缀
    private static final String CACHE_KEY_PREFIX_ALL = "dept:descendants:";
    // 1小时
    private static final long CACHE_EXPIRE_SECONDS = 3600;

    /**
     * 获取子部门ID列表(带Redis缓存) - 只查一层
     */
    public List<Long> getChildDeptIds(Long orgId) {
        String cacheKey = CACHE_KEY_PREFIX + orgId;

        // 1. 先从缓存获取
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取子部门列表, orgId: {}", orgId);
            return (List<Long>) cached;
        }

        // 2. 缓存未命中,查询数据库
        long startTime = System.currentTimeMillis();
        List<DeptDO> deptDOS = getChildDeptList(orgId);
        List<Long> deptIds = deptDOS.stream()
                .map(DeptDO::getId)
                .collect(Collectors.toList());
        long queryTime = System.currentTimeMillis() - startTime;

        log.info("从数据库查询子部门列表, orgId: {}, 耗时: {}ms, 结果数: {}",
                orgId, queryTime, deptIds.size());

        // 3. 写入缓存
        redisTemplate.opsForValue().set(cacheKey, deptIds, CACHE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        return deptIds;
    }

    /**
     * 递归获取所有子孙部门ID列表(带Redis缓存)
     *
     * @param orgId 部门ID
     * @return 包含自己及所有子孙部门的ID列表
     */
    public List<Long> getAllDescendantDeptIds(Long orgId) {
        String cacheKey = CACHE_KEY_PREFIX_ALL + orgId;

        // 1. 先从缓存获取
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取递归子部门列表, orgId: {}", orgId);
            return (List<Long>) cached;
        }

        // 2. 缓存未命中,递归查询
        long startTime = System.currentTimeMillis();
        List<Long> result = new ArrayList<>();
        // 先加上自己
        result.add(orgId);

        // 递归收集所有子孙部门
        // 使用Set防止循环引用
        collectAllDescendants(orgId, result, new HashSet<>());

        long queryTime = System.currentTimeMillis() - startTime;
        log.info("递归查询所有子孙部门, orgId: {}, 耗时: {}ms, 结果数: {}",
                orgId, queryTime, result.size());

        // 3. 写入缓存
        redisTemplate.opsForValue().set(cacheKey, result, CACHE_EXPIRE_SECONDS, TimeUnit.SECONDS);

        return result;
    }

    /**
     * 递归收集所有子孙部门ID
     *
     * @param parentId 父部门ID
     * @param result 结果列表
     * @param visited 已访问部门集合(防止循环引用)
     */
    private void collectAllDescendants(Long parentId, List<Long> result, Set<Long> visited) {
        // 防止循环引用导致死循环
        if (visited.contains(parentId)) {
            log.warn("检测到部门循环引用, parentId: {}", parentId);
            return;
        }
        visited.add(parentId);

        // 查询直接子部门
        List<DeptDO> children = getChildDeptList(parentId);

        if (children == null || children.isEmpty()) {
            // 没有子部门,递归结束
            return;
        }

        // 遍历每个子部门
        for (DeptDO child : children) {
            Long childId = child.getId();

            // 避免重复添加
            if (!result.contains(childId)) {
                result.add(childId);

                // 递归查询子部门的子部门
                collectAllDescendants(childId, result, visited);
            }
        }
    }

    /**
     * 清除指定机构的缓存(包括递归缓存)
     * 在部门结构变化时调用
     */
    public void evictCache(Long orgId) {
        // 清除一层子部门缓存
        String cacheKey = CACHE_KEY_PREFIX + orgId;
        redisTemplate.delete(cacheKey);

        // 清除递归子部门缓存
        String cacheKeyAll = CACHE_KEY_PREFIX_ALL + orgId;
        redisTemplate.delete(cacheKeyAll);

        log.info("清除部门缓存(含递归), orgId: {}", orgId);
    }

    /**
     * 清除所有部门缓存
     * 在批量修改部门结构时调用
     */
    public void evictAllCache() {
        // 清除一层子部门缓存
        Set<String> keys = redisTemplate.keys(CACHE_KEY_PREFIX + "*");
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }

        // 清除递归子部门缓存
        Set<String> keysAll = redisTemplate.keys(CACHE_KEY_PREFIX_ALL + "*");
        if (!keysAll.isEmpty()) {
            redisTemplate.delete(keysAll);
        }

        int totalCount = keys.size() + keysAll.size();
        log.info("清除所有部门缓存, 数量: {}", totalCount);
    }

    @Override
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为操作一个部门，涉及到多个缓存
    public Long createDept(DeptSaveReqVO createReqVO) {
        if (createReqVO.getParentId() == null) {
            createReqVO.setParentId(DeptDO.PARENT_ID_ROOT);
        }
        // 校验父部门的有效性
        validateParentDept(null, createReqVO.getParentId());
        // 校验部门名的唯一性
        validateDeptNameUnique(null, createReqVO.getParentId(), createReqVO.getOrgShortname());

        // 检查是否有相同名称或机构代码
        DeptDO existingDept = deptMapper.selectByNameAndOrgCode(createReqVO.getOrgShortname(), createReqVO.getOrgCode(),0);

        if (existingDept != null) {
            // 如果存在重复，返回错误信息或抛出异常
            throw exception(DEPT_EXITS);
        }


        // 生成部门编码（带分布式锁）
        String orgNum = generateDeptCodeWithLock();

        // 插入部门
        DeptDO dept = BeanUtils.toBean(createReqVO, DeptDO.class);
        dept.setOrgNum(orgNum); // 设置生成的部门编码
        deptMapper.insert(dept);

        if (dept.getParentId() != 0) {
            DeptDO parentDept = deptMapper.selectById(dept.getParentId());
            dept.setOrgPath(parentDept.getOrgPath() + "/" + dept.getId());
        } else {
            dept.setOrgPath("/0/" + dept.getId());
        }

        deptMapper.updateById(dept);

        evictAllCache();
        return dept.getId();
    }

    /**
     * 使用分布式锁生成部门编码
     *
     * @return 生成的部门编码
     */
    private String generateDeptCodeWithLock() {
        RLock lock = redissonClient.getLock(DEPT_CODE_LOCK_KEY);
        try {
            // 尝试获取锁，最多等待3秒，10秒后自动释放
            if (!lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                throw exception(DEPT_CODE_GENERATE_ERROR);
            }

            return generateDeptCode();
        } catch (InterruptedException e) {
            log.error("获取部门编码锁失败", e);
            throw exception(DEPT_CODE_GENERATE_ERROR);
        } finally {
            // 确保锁始终被释放
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 生成部门编码
     * 规则：G4 + 6位数字（从最新部门ID + 1，不足6位补0）
     */
    private String generateDeptCode() {
        // 查询部门表的最新一条记录
        DeptDO latestDept = deptMapper.selectOne(new QueryWrapper<DeptDO>()
                .orderByDesc("id")
                .last("limit 1"));

        // 生成新的部门编码
        long nextId = (latestDept != null) ? latestDept.getId() + 1 : 1;
        String numberPart = StringUtils.leftPad(String.valueOf(nextId), DEPT_CODE_DIGITS, "0");

        return DEPT_CODE_PREFIX + numberPart;
    }

    @Override
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为操作一个部门，涉及到多个缓存
    public void updateDept(DeptSaveReqVO updateReqVO) {
        if (updateReqVO.getParentId() == null) {
            updateReqVO.setParentId(DeptDO.PARENT_ID_ROOT);
        }
        // 校验自己存在
        validateDeptExists(updateReqVO.getId());
        // 校验父部门的有效性
        validateParentDept(updateReqVO.getId(), updateReqVO.getParentId());
        // 校验部门名的唯一性
        validateDeptNameUnique(updateReqVO.getId(), updateReqVO.getParentId(), updateReqVO.getOrgShortname());

        // 检查是否有相同名称或机构代码
        DeptDO existingDept = deptMapper.selectByNameAndOrgCodeAndId(updateReqVO.getOrgShortname(), updateReqVO.getOrgCode(), updateReqVO.getId(),0);

        if (existingDept != null) {
            // 如果存在重复，返回错误信息或抛出异常
            throw exception(DEPT_EXITS);
        }

        // 更新部门
        DeptDO updateObj = BeanUtils.toBean(updateReqVO, DeptDO.class);

        if (updateObj.getParentId() != 0) {
            DeptDO parentDept = deptMapper.selectById(updateObj.getParentId());
            updateObj.setOrgPath(parentDept.getOrgPath() + "/" + updateObj.getId());
        } else {
            updateObj.setOrgPath("/0/" + updateObj.getId());
        }

        deptMapper.updateById(updateObj);
        evictAllCache();

    }

    @Override
    @CacheEvict(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存，因为操作一个部门，涉及到多个缓存
    public void deleteDept(Long id) {
        // 校验是否存在
        validateDeptExists(id);
        // 校验是否有子部门
        if (deptMapper.selectCountByParentId(id) > 0) {
            throw exception(DEPT_EXITS_CHILDREN);
        }
        // 删除部门
        deptMapper.deleteById(id);
        evictAllCache();
    }

    @VisibleForTesting
    void validateDeptExists(Long id) {
        if (id == null) {
            return;
        }
        DeptDO dept = deptMapper.selectById(id);
        if (dept == null) {
            throw exception(DEPT_NOT_FOUND);
        }
    }

    @VisibleForTesting
    void validateParentDept(Long id, Long parentId) {
        if (parentId == null || DeptDO.PARENT_ID_ROOT.equals(parentId)) {
            return;
        }
        // 1. 不能设置自己为父部门
        if (Objects.equals(id, parentId)) {
            throw exception(DEPT_PARENT_ERROR);
        }
        // 2. 父部门不存在
        DeptDO parentDept = deptMapper.selectById(parentId);
        if (parentDept == null) {
            throw exception(DEPT_PARENT_NOT_EXITS);
        }
        // 3. 递归校验父部门，如果父部门是自己的子部门，则报错，避免形成环路
        if (id == null) { // id 为空，说明新增，不需要考虑环路
            return;
        }
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            // 3.1 校验环路
            parentId = parentDept.getParentId();
            if (Objects.equals(id, parentId)) {
                throw exception(DEPT_PARENT_IS_CHILD);
            }
            // 3.2 继续递归下一级父部门
            if (parentId == null || DeptDO.PARENT_ID_ROOT.equals(parentId)) {
                break;
            }
            parentDept = deptMapper.selectById(parentId);
            if (parentDept == null) {
                break;
            }
        }
    }

    @VisibleForTesting
    void validateDeptNameUnique(Long id, Long parentId, String name) {
        DeptDO dept = deptMapper.selectByParentIdAndName(parentId, name);
        if (dept == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的部门
        if (id == null) {
            throw exception(DEPT_NAME_DUPLICATE);
        }
        if (ObjectUtil.notEqual(dept.getId(), id)) {
            throw exception(DEPT_NAME_DUPLICATE);
        }
    }

    @Override
    public DeptDO getDept(Long id) {
        return deptMapper.selectById(id);
    }

    @Override
    public List<DeptDO> getDeptList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return deptMapper.selectBatchIds(ids);
    }

    /**
     * 分支机构的列表和机构部门的列表都是使用的这个接口，是通过orgDeptFlag区分的，
     * 0为分支机构，1为机构部门
     * 分支机构逻辑改为：返回当前用户所属机构、所属机构所有父级机构、所属机构的所有子机构
     * 机构部门查询逻辑中有一个所属机构条件，下拉列表中的所属机构已经做了数据权限控制，所以不需要再做数据权限控制了
     */
    @Override
    public List<DeptDO> getDeptList(DeptListReqVO reqVO) {
        if(ObjectUtil.isNotNull(reqVO.getOrgDeptFlag()) && reqVO.getOrgDeptFlag() == 0){
            // 查询分支机构列表
            // 当前用户所属部门
            DeptDO userDept = getUserDept();
            // 查询当前用户所属机构的所有父级机构
            reqVO.getDeptIdList().addAll(Convert.toList(Long.class, userDept.getOrgPath().split("/")).stream().filter(Objects::nonNull).toList());
            // 将所有子机构的id加入集合
            reqVO.getDeptIdList().addAll(getChildDeptList(Collections.singleton(userDept.getId())).stream().map(DeptDO::getId).toList());
        }
        List<DeptDO> list = deptMapper.selectList(reqVO);
        list.sort(Comparator.comparing(DeptDO::getSort));
        return list;
    }

    @Override
    public List<DeptDO> getChildDeptList(Collection<Long> ids) {
        List<DeptDO> children = new LinkedList<>();
        // 遍历每一层
        Collection<Long> parentIds = ids;
        for (int i = 0; i < Short.MAX_VALUE; i++) { // 使用 Short.MAX_VALUE 避免 bug 场景下，存在死循环
            // 查询当前层，所有的子部门
            List<DeptDO> depts = deptMapper.selectListByParentId(parentIds);
            // 1. 如果没有子部门，则结束遍历
            if (CollUtil.isEmpty(depts)) {
                break;
            }
            // 2. 如果有子部门，继续遍历
            children.addAll(depts);
            parentIds = convertSet(depts, DeptDO::getId);
        }
        return children;
    }

    public List<DeptDO> getNextChildDeptList(Collection<Long> ids) {

        // 查询当前层，所有的子部门
        return deptMapper.selectListByParentId(ids);
    }

    @Override
    public List<DeptDO> getDeptListByLeaderUserId(Long id) {
        return deptMapper.selectListByLeaderUserId(id);
    }

    @Override
    @DataPermission(enable = false) // 禁用数据权限，避免建立不正确的缓存
    @Cacheable(cacheNames = RedisKeyConstants.DEPT_CHILDREN_ID_LIST, key = "#id")
    public Set<Long> getChildDeptIdListFromCache(Long id) {
        List<DeptDO> children = getChildDeptList(id);
        return convertSet(children, DeptDO::getId);
    }

    @Override
    public void validateDeptList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 获得科室信息
        Map<Long, DeptDO> deptMap = getDeptMap(ids);
        // 校验
        ids.forEach(id -> {
            DeptDO dept = deptMap.get(id);
            if (dept == null) {
                throw exception(DEPT_NOT_FOUND);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(dept.getStatus())) {
                throw exception(DEPT_NOT_ENABLE, dept.getName());
            }
        });
    }

    @Override
    public String getDeptCode() {
        // 查询部门表的最新一条
        DeptDO deptDO = deptMapper.selectOne(new QueryWrapper<DeptDO>().orderByDesc("id").last("limit 1"));
        /*
         * id+1得到新count值
         * count补零到6位(如 000001)
         * 最后加上前缀"G4"组成完整的机构ID
         */
        if (deptDO != null) {
            String count = String.valueOf(deptDO.getId() + 1);
            return "G4" + StringUtils.leftPad(count, 6, "0");
        }
        return "";
    }

    @Override
    public DeptDO getByShortName(String orgShortName) {
        DeptDO deptDO = deptMapper.selectOne(new LambdaQueryWrapper<DeptDO>().eq(DeptDO::getOrgShortname, orgShortName));
        return deptDO;
    }

    @Override
    public boolean examineOrganizationInstitutionalBalance(Long deptId, BigDecimal confirmAmount) {
        // 查询机构信息
        DeptDO organization = deptMapper.selectById(deptId);

        // 判断机构信息等级
        int level = organization.getOrgPath().split("/").length - 2;

        if (level == 4) {
            // 获取父级机构信息
            organization = deptMapper.selectById(organization.getParentId());
        }

        return organization.getInstitutionalBalance().compareTo(confirmAmount) > 0;
    }

    @Override
    public boolean examineOrganizationCreditBalance(Long deptId, BigDecimal confirmAmount) {
        // 查询机构信息
        DeptDO organization = deptMapper.selectById(deptId);

        // 判断机构信息等级
        int level = organization.getOrgPath().split("/").length - 2;

        // 如果机构等级是 3 且没有启用授信余额
        if (level == 3 && "否".equals(organization.getEnableCreditBalance())) {
            return false;
        }

        if (level == 4) {
            // 获取父级机构信息
            organization = deptMapper.selectById(organization.getParentId());
        }

        return organization.getCreditBalance().compareTo(confirmAmount) > 0;
    }

    @Override
    public void createDeptSon(DeptSonSaveReqVO createReqVO) {
        if (createReqVO.getParentId() == null) {
            createReqVO.setParentId(DeptDO.PARENT_QINGMIN_ID_ROOT);
        }
        validateParentDept(createReqVO.getParentId(), null);

        // 检查是否有相同名称或机构代码
        DeptDO existingDept = deptMapper.selectByNameAndOrgCode(createReqVO.getOrgShortname(), createReqVO.getOrgCode(),1);

        if (existingDept != null) {
            // 如果存在重复，返回错误信息或抛出异常
            throw exception(DEPT_EXITS);
        }

        DeptDO dept = BeanUtils.toBean(createReqVO, DeptDO.class);
        dept.setOrgDeptFlag(1);
        deptMapper.insert(dept);

        if (dept.getParentId() != 0) {
            DeptDO parentDept = deptMapper.selectById(dept.getParentId());
            dept.setOrgPath(parentDept.getOrgPath() + "/" + dept.getId());
        } else {
            dept.setOrgPath("/0/" + dept.getId());
        }

        deptMapper.updateById(dept);
        // 修改负责人标识
        if (dept.getLeaderUserId() != null) {
            AdminUserDO user = userMapper.selectById(dept.getLeaderUserId());
            if (user != null) {
                user.setIsLeader(true);
                userMapper.updateById(user);
            }
        }
    }

    @Override
    public void updateDeptSon(DeptSonSaveReqVO updateReqVO) {
        DeptDO dept = deptMapper.selectById(updateReqVO.getId());
        if (dept == null) {
            throw exception(DEPT_NOT_FOUND);
        }

         // 检查是否有相同名称或机构代码
        DeptDO existingDept = deptMapper.selectByNameAndOrgCodeAndId(updateReqVO.getOrgShortname(), updateReqVO.getOrgCode(), updateReqVO.getId(),1);

        if (existingDept != null) {
            // 如果存在重复，返回错误信息或抛出异常
            throw exception(DEPT_EXITS);
        }

        DeptDO updateObj = BeanUtils.toBean(updateReqVO, DeptDO.class);
        if (dept.getParentId() != 0) {
            DeptDO parentDept = deptMapper.selectById(dept.getParentId());
            updateObj.setOrgPath(parentDept.getOrgPath() + "/" + dept.getId());
        } else {
            updateObj.setOrgPath("/0/" + dept.getId());
        }
        deptMapper.updateById(updateObj);
        // 修改负责人标识
        if (updateObj.getLeaderUserId() != null && !updateObj.getLeaderUserId().equals(dept.getLeaderUserId())) {
            if (dept.getLeaderUserId() != null) {
                AdminUserDO user = userMapper.selectById(dept.getLeaderUserId());
                if (user != null) {
                    user.setIsLeader(false);
                    userMapper.updateById(user);
                }
            }
            AdminUserDO user = userMapper.selectById(updateObj.getLeaderUserId());
            if (user != null) {
                user.setIsLeader(true);
                userMapper.updateById(user);
            }
        }
    }

    /**
     * 生成指定长度的随机字符串
     *
     * @param length 需要生成的字符串长度
     * @return 生成的随机字符串
     */
    private String generateRandomString(int length) {
        // 定义随机字符串可能包含的字符
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);

        // 随机生成指定长度的字符串
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    @Override
    public String generateAppSecret(Long id) {
        // 验证部门是否存在
        DeptDO dept = deptMapper.selectById(id);
        if (dept == null) {
            throw exception(DEPT_NOT_FOUND);
        }

        // 生成密钥字符串：机构代码 + 机构ID + 6位随机字符
        String secretString = dept.getOrgCode() + id + generateRandomString(6);

        // 使用Base64编码
        String appSecret = Base64.getEncoder().encodeToString(secretString.getBytes());

        // 更新部门的密钥信息
        dept.setAppSecret(appSecret);
        deptMapper.updateById(dept);

        return appSecret;
    }

    @Override
    public DeptDO getUserDept() {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser == null) {
            throw new ServiceException(500, "无法获取当前用户信息");
        }
        AdminUserDO adminUserDO = userMapper.selectById(loginUser.getId());
        DeptDO currentOrg = deptMapper.selectById(adminUserDO.getDeptId());
        if (currentOrg == null) {
            throw new ServiceException(500, "无法获取当前用户机构信息");
        }
        return currentOrg;
    }

    @Override
    public List<DeptDO> getCurrentDeptList() {
        Long deptId = getLoginUserDeptId();
        List<DeptDO> deptList = deptMapper.selectList(new LambdaQueryWrapper<DeptDO>()
                .eq(DeptDO::getId, deptId)
                .eq(DeptDO::getStatus, CommonStatusEnum.ENABLE.getStatus()));

        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);
        deptList.addAll(getChildDeptList(deptIds));
        deptList.sort(Comparator.comparing(DeptDO::getSort));
        return deptList;
    }

    @Override
    public List<DeptDO> getCurrentDeptLevelList() {
        Long deptId = getLoginUserDeptId();
        List<DeptDO> deptList = deptMapper.selectList(new LambdaQueryWrapper<DeptDO>()
                .eq(DeptDO::getId, deptId)
                .eq(DeptDO::getStatus, CommonStatusEnum.ENABLE.getStatus())
                .eq(DeptDO::getOrgDeptFlag, CommonStatusEnum.ENABLE.getStatus()));

        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);
        deptList.addAll(getNextChildDeptList(deptIds));
        deptList.sort(Comparator.comparing(DeptDO::getSort));
        return deptList;
    }

    @Override
    public String repaymentToSecondOrganization(Long id) {
        if (id == null) {
            return "机构id为空";
        }

        // 查询三级机构信息
        DeptDO threeOrganization = deptMapper.selectById(id);
        if (threeOrganization == null) {
            return "机构未找到";
        }

        // 计算机构等级
        String orgPath = threeOrganization.getOrgPath();
        int level = orgPath.split("/").length - 2;

        if (level == 3) {
            // 获取父级（二级机构）
            DeptDO secondOrganization = deptMapper.selectById(threeOrganization.getParentId());

            if (secondOrganization != null) {
                // 将三级机构余额转给二级机构
                LambdaUpdateWrapper<DeptDO> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(DeptDO::getId, secondOrganization.getId())
                        .setSql("institutional_balance = institutional_balance + " + threeOrganization.getInstitutionalBalance());
                deptMapper.update(null, updateWrapper);

                // 清空三级机构余额
                LambdaUpdateWrapper<DeptDO> resetWrapper = new LambdaUpdateWrapper<>();
                resetWrapper.eq(DeptDO::getId, threeOrganization.getId())
                        .set(DeptDO::getInstitutionalBalance, 0);
                deptMapper.update(null, resetWrapper);

                return "余额返还成功";
            } else {
                return "二级机构未找到";
            }
        } else {
            return "机构等级不正确";
        }
    }

    @Override
    public void updateDeptStatus(Long id, Integer status) {
        // 校验机构是否存在
        validateDeptExists(id);

        // 校验状态值是否合法
        if (!CommonStatusEnum.isEnable(status) && !CommonStatusEnum.isDisable(status)) {
            throw exception(DEPT_STATUS_ERROR);
        }

        // 如果是禁用状态,则校验是否存在子机构
        if (CommonStatusEnum.DISABLE.getStatus().equals(status)) {
            // 校验是否有启用中的子机构
            if (deptMapper.selectCountByParentIdAndStatus(id, CommonStatusEnum.ENABLE.getStatus()) > 0) {
                throw exception(DEPT_DISABLE_HAVE_CHILDREN);
            }
        }

        // 更新机构状态
        deptMapper.update(null, new LambdaUpdateWrapper<DeptDO>()
                .eq(DeptDO::getId, id)
                .set(DeptDO::getStatus, status));
    }

    @Override
    public void updateMonthLimit(DeptLimitVO deptLimitVO) {
        DeptDO deptDO = new DeptDO();
        deptDO.setId(deptLimitVO.getId());
        deptDO.setMonthlyLimitStatus(deptLimitVO.getMonthlyLimitStatus());
        deptDO.setMonthlyLimitAmount(deptLimitVO.getMonthlyLimitAmount());
        deptMapper.updateById(deptDO);
    }

    @Override
    public DeptLimitVO getMonthLimit(Long id) {
        return BeanUtils.toBean(deptMapper.selectById(id), DeptLimitVO.class);
    }
    @Override
    public boolean updateDeptBalanceAtomic(Long deptId, BigDecimal balanceChange) {
        if (deptId == null || balanceChange == null || balanceChange.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }

        try {
            // 使用数据库的原子操作更新余额
            LambdaUpdateWrapper<DeptDO> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DeptDO::getId, deptId);

            if (balanceChange.compareTo(BigDecimal.ZERO) > 0) {
                // 增加余额
                updateWrapper.setSql("institutional_balance = institutional_balance + " + balanceChange);
            } else {
                // 减少余额（balanceChange已经是负数）
                updateWrapper.setSql("institutional_balance = institutional_balance + (" + balanceChange + ")");
            }

            // 执行更新并检查影响行数
            int updateCount = deptMapper.update(null, updateWrapper);
            return updateCount > 0;

        } catch (Exception e) {
            log.error("原子更新部门余额失败：deptId={}, balanceChange={}", deptId, balanceChange, e);
            return false;
        }
    }

    @Override
    public DeptNameVO getDeptName(String url) {
        DeptNameVO vo = new DeptNameVO();
        vo.setUrl(url);
        vo.setDeptName(deptMapper.getDeptName(url + "%"));
        return vo;
    }
}
