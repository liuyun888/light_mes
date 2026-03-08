package cn.c2p.mes.module.system.service.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.enums.CommonStatusEnum;
import cn.c2p.mes.framework.common.exception.ServiceException;
import cn.c2p.mes.framework.common.pojo.CommonResult;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.collection.CollectionUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.common.util.validation.ValidationUtils;
import cn.c2p.mes.framework.datapermission.core.util.DataPermissionUtils;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.security.core.util.SecurityFrameworkUtils;
import cn.c2p.mes.framework.web.core.util.WebFrameworkUtils;
import cn.c2p.mes.module.infra.api.config.ConfigApi;
import cn.c2p.mes.module.infra.api.file.FileApi;
import cn.c2p.mes.module.system.controller.admin.auth.vo.AuthRegisterReqVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.UserPersonalInfoRespVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.profile.UserProfileUpdatePasswordReqVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.profile.UserProfileUpdateReqVO;
import cn.c2p.mes.module.system.controller.admin.user.vo.user.*;
import cn.c2p.mes.module.system.controller.admin.usersdetail.vo.UsersDetailSaveReqVO;
import cn.c2p.mes.module.system.dal.dataobject.dept.DeptDO;
import cn.c2p.mes.module.system.dal.dataobject.dept.UserPostDO;
import cn.c2p.mes.module.system.dal.dataobject.permission.RoleDO;
import cn.c2p.mes.module.system.dal.dataobject.permission.UserRoleDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import cn.c2p.mes.module.system.dal.dataobject.usersdetail.UsersDetailDO;
import cn.c2p.mes.module.system.dal.mysql.dept.DeptMapper;
import cn.c2p.mes.module.system.dal.mysql.dept.UserPostMapper;
import cn.c2p.mes.module.system.dal.mysql.permission.RoleMapper;
import cn.c2p.mes.module.system.dal.mysql.permission.UserRoleMapper;
import cn.c2p.mes.module.system.dal.mysql.user.AdminUserMapper;
import cn.c2p.mes.module.system.dal.mysql.usersdetail.UsersDetailMapper;
import cn.c2p.mes.module.system.dal.redis.RedisKeyConstants;
import cn.c2p.mes.module.system.service.dept.DeptService;
import cn.c2p.mes.module.system.service.dept.PostService;
import cn.c2p.mes.module.system.service.permission.PermissionService;
import cn.c2p.mes.module.system.service.tenant.TenantService;
import cn.c2p.mes.module.system.service.usersdetail.UsersDetailService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.annotations.VisibleForTesting;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.c2p.mes.framework.common.util.collection.CollectionUtils.convertList;
import static cn.c2p.mes.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.c2p.mes.module.system.enums.ErrorCodeConstants.*;
import static cn.c2p.mes.module.system.enums.LogRecordConstants.*;

/**
 * 后台用户 Service 实现类
 *
 * @author lyk
 */
@Service("adminUserService")
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    static final String USER_INIT_PASSWORD_KEY = "system.user.init-password";

    @Resource
    private AdminUserMapper userMapper;
    @Resource
    private DeptMapper deptMapper;
    @Resource
    private DeptService deptService;
    @Resource
    private PostService postService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private TenantService tenantService;

    @Resource
    private UserPostMapper userPostMapper;

    @Resource
    private FileApi fileApi;
    @Resource
    private ConfigApi configApi;

    @Resource
    private UsersDetailService usersDetailService;
    @Resource
    private UsersDetailMapper usersDetailMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_CREATE_SUB_TYPE, bizNo = "{{#user.id}}",
            success = SYSTEM_USER_CREATE_SUCCESS)
    public Long createUser(UserSaveReqVO createReqVO) {
        // 1.1 校验账户配合
        tenantService.handleTenantInfo(tenant -> {
            long count = userMapper.selectCount();
            if (count >= tenant.getAccountCount()) {
                throw exception(USER_COUNT_MAX, tenant.getAccountCount());
            }
        });
        // 1.2 校验正确性
        validateUserForCreateOrUpdate(null, createReqVO.getUsername(),
                createReqVO.getMobile(), createReqVO.getEmail(), createReqVO.getDeptId(), createReqVO.getPostIds());
        // 1.3 新增用户没有赋角色时，给“默认角色”
        if (CollUtil.isEmpty(createReqVO.getRoleIds())) {
            createReqVO.setRoleIds(Collections.singleton(2L));
        }
        // 2.1 插入用户
        AdminUserDO user = BeanUtils.toBean(createReqVO, AdminUserDO.class);
        DeptDO deptDO = deptService.getDept(createReqVO.getDeptId());
        user.setUsername(createReqVO.getUsername() + "@" + deptDO.getOrgCode());
        // 默认开启
        user.setStatus(CommonStatusEnum.ENABLE.getStatus());
        // 加密密码
        user.setPassword(encodePassword(createReqVO.getPassword()));
        userMapper.insert(user);
        // 2.2 插入关联岗位
        if (CollectionUtil.isNotEmpty(user.getPostIds())) {
            userPostMapper.insertBatch(convertList(user.getPostIds(),
                    postId -> new UserPostDO().setUserId(user.getId()).setPostId(postId)));
        }

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("user", user);

        // 4.保存用户详情信息
        UsersDetailSaveReqVO usersDetailSaveReqVO = createReqVO.getUsersDetailSaveReqVO();
        usersDetailSaveReqVO.setId(user.getId());
        usersDetailService.createUsersDetail(usersDetailSaveReqVO);


        if (user.getId() == 1) {
            throw exception(ROLE_CAN_NOT_UPDATE_SYSTEM_TYPE_ROLE);
        }
        permissionService.assignUserRole(user.getId(), createReqVO.getRoleIds());

        return user.getId();
    }


    @Override
    public Long registerUser(AuthRegisterReqVO registerReqVO) {
        // 1.1 校验账户配合
        tenantService.handleTenantInfo(tenant -> {
            long count = userMapper.selectCount();
            if (count >= tenant.getAccountCount()) {
                throw exception(USER_COUNT_MAX, tenant.getAccountCount());
            }
        });
        // 1.2 校验正确性
        validateUserForCreateOrUpdate(null, registerReqVO.getUsername(), null, null, null, null);

        // 2. 插入用户
        AdminUserDO user = BeanUtils.toBean(registerReqVO, AdminUserDO.class);
        user.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 默认开启
        user.setPassword(encodePassword(registerReqVO.getPassword())); // 加密密码
        userMapper.insert(user);
        // 3.插入用户详情信息
        UsersDetailDO usersDetailDO = new UsersDetailDO();
        usersDetailDO.setId(user.getId());
        usersDetailDO.setNickname(registerReqVO.getNickname());
        usersDetailDO.setUsername(registerReqVO.getUsername());
        usersDetailDO.setPwd(registerReqVO.getPassword());
        usersDetailMapper.insert(usersDetailDO);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = SYSTEM_USER_UPDATE_SUCCESS)
    public void updateUser(UserSaveReqVO updateReqVO) {
        // 特殊：此处不更新密码
        updateReqVO.setPassword(null);
        // 1. 校验正确性
        AdminUserDO oldUser = validateUserForCreateOrUpdate(updateReqVO.getId(), updateReqVO.getUsername(),
                updateReqVO.getMobile(), updateReqVO.getEmail(), updateReqVO.getDeptId(), updateReqVO.getPostIds());

        // 2.1 更新用户
        AdminUserDO updateObj = BeanUtils.toBean(updateReqVO, AdminUserDO.class);
        DeptDO deptDO = deptService.getDept(updateReqVO.getDeptId());
        updateObj.setUsername(updateReqVO.getUsername() + "@" + deptDO.getOrgCode());
        userMapper.updateById(updateObj);
        // 2.2 更新岗位
        updateUserPost(updateReqVO, updateObj);
        // 2.3更新用户详情信息
        usersDetailService.updateUserDetail(updateReqVO.getId(), updateReqVO.getUsersDetailSaveReqVO());

        if (updateReqVO.getId() == 1) {
            throw exception(ROLE_CAN_NOT_UPDATE_SYSTEM_TYPE_ROLE);
        }
        permissionService.assignUserRole(updateReqVO.getId(), updateReqVO.getRoleIds());

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(oldUser, UserSaveReqVO.class));
        LogRecordContext.putVariable("user", oldUser);
    }

    private void updateUserPost(UserSaveReqVO reqVO, AdminUserDO updateObj) {
        Long userId = reqVO.getId();
        Set<Long> dbPostIds = convertSet(userPostMapper.selectListByUserId(userId), UserPostDO::getPostId);
        // 计算新增和删除的岗位编号
        Set<Long> postIds = CollUtil.emptyIfNull(updateObj.getPostIds());
        Collection<Long> createPostIds = CollUtil.subtract(postIds, dbPostIds);
        Collection<Long> deletePostIds = CollUtil.subtract(dbPostIds, postIds);
        // 执行新增和删除。对于已经授权的岗位，不用做任何处理
        if (!CollectionUtil.isEmpty(createPostIds)) {
            userPostMapper.insertBatch(convertList(createPostIds,
                    postId -> new UserPostDO().setUserId(userId).setPostId(postId)));
        }
        if (!CollectionUtil.isEmpty(deletePostIds)) {
            userPostMapper.deleteByUserIdAndPostId(userId, deletePostIds);
        }
    }

    @Override
    public void updateUserLogin(Long id, String loginIp) {
        userMapper.updateById(new AdminUserDO().setId(id).setLoginIp(loginIp).setLoginDate(LocalDateTime.now()));
    }

    @Override
    public void updateUserProfile(Long id, UserProfileUpdateReqVO reqVO) {
        // 校验正确性
        validateUserExists(id);
        validateEmailUnique(id, reqVO.getEmail());
//        validateMobileUnique(id, reqVO.getMobile());
        // 执行更新
        userMapper.updateById(BeanUtils.toBean(reqVO, AdminUserDO.class).setId(id));
    }

    @Override
    public void updateUserPassword(Long id, UserProfileUpdatePasswordReqVO reqVO) {
        // 校验旧密码密码
        validateOldPassword(id, reqVO.getOldPassword());
        // 执行更新
        AdminUserDO updateObj = new AdminUserDO().setId(id);
        updateObj.setPassword(encodePassword(reqVO.getNewPassword())); // 加密密码
        userMapper.updateById(updateObj);
    }

    @Override
    public String updateUserAvatar(Long id, InputStream avatarFile) {
        validateUserExists(id);
        // 存储文件
        String avatar = fileApi.createFile(IoUtil.readBytes(avatarFile));
        // 更新路径
        AdminUserDO sysUserDO = new AdminUserDO();
        sysUserDO.setId(id);
        sysUserDO.setAvatar(avatar);
        userMapper.updateById(sysUserDO);
        return avatar;
    }

    @Override
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_UPDATE_PASSWORD_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_USER_UPDATE_PASSWORD_SUCCESS)
    public void updateUserPassword(Long id, String password) {
        // 1. 校验用户存在
        AdminUserDO user = validateUserExists(id);

        // 2. 更新密码
        AdminUserDO updateObj = new AdminUserDO();
        updateObj.setId(id);
        updateObj.setIsReset(true);
        updateObj.setPassword(encodePassword(password)); // 加密密码
        userMapper.updateById(updateObj);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("user", user);
        LogRecordContext.putVariable("newPassword", updateObj.getPassword());
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        // 校验用户存在
        validateUserExists(id);
        // 更新状态
        AdminUserDO updateObj = new AdminUserDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        userMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_USER_DELETE_SUCCESS)
    public void deleteUser(Long id) {
        // 1. 校验用户存在
        AdminUserDO user = validateUserExists(id);

        // 2.1 删除用户
        userMapper.deleteById(id);
        // 2.2 删除用户关联数据
        permissionService.processUserDeleted(id);
        // 2.2 删除用户岗位
        userPostMapper.deleteByUserId(id);
        // 2.3 删除用户详情信息
        usersDetailService.deleteUsersDetail(id);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("user", user);
    }

    @Override
    public AdminUserDO getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public AdminUserDO getUserByMobile(String mobile) {
        return userMapper.selectByMobile(mobile);
    }

    @Override
    public PageResult<AdminUserDO> getUserPage(UserPageReqVO reqVO) {
        return userMapper.selectPage(reqVO, getDeptCondition(reqVO.getDeptId()));
    }

    @Override
    public AdminUserDO getUser(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<AdminUserDO> getUserListByDeptIds(Collection<Long> deptIds) {
        if (CollUtil.isEmpty(deptIds)) {
            return Collections.emptyList();
        }
        return userMapper.selectListByDeptIds(deptIds);
    }

    @Override
    public List<AdminUserDO> getUserListByPostIds(Collection<Long> postIds) {
        if (CollUtil.isEmpty(postIds)) {
            return Collections.emptyList();
        }
        Set<Long> userIds = convertSet(userPostMapper.selectListByPostIds(postIds), UserPostDO::getUserId);
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        return userMapper.selectBatchIds(userIds);
    }

    @Override
    public List<AdminUserDO> getUserList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return userMapper.selectBatchIds(ids);
    }

    @Override
    public void validateUserList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 获得岗位信息
        List<AdminUserDO> users = userMapper.selectBatchIds(ids);
        Map<Long, AdminUserDO> userMap = CollectionUtils.convertMap(users, AdminUserDO::getId);
        // 校验
        ids.forEach(id -> {
            AdminUserDO user = userMap.get(id);
            if (user == null) {
                throw exception(USER_NOT_EXISTS);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus())) {
                throw exception(USER_IS_DISABLE, user.getNickname());
            }
        });
    }

    @Override
    public List<AdminUserDO> getUserListByNickname(String nickname) {
        return userMapper.selectListByNickname(nickname);
    }

    /**
     * 获得部门条件：查询指定部门的子部门编号们，包括自身
     *
     * @param deptId 部门编号
     * @return 部门编号集合
     */
    private Set<Long> getDeptCondition(Long deptId) {
        if (deptId == null) {
            return Collections.emptySet();
        }
        Set<Long> deptIds = convertSet(deptService.getChildDeptList(deptId), DeptDO::getId);
        deptIds.add(deptId); // 包括自身
        return deptIds;
    }

    private AdminUserDO validateUserForCreateOrUpdate(Long id, String username, String mobile, String email,
                                                      Long deptId, Set<Long> postIds) {
        // 关闭数据权限，避免因为没有数据权限，查询不到数据，进而导致唯一校验不正确
        return DataPermissionUtils.executeIgnore(() -> {
            // 校验用户存在
            AdminUserDO user = validateUserExists(id);
            // 校验用户名唯一
            validateUsernameUnique(id, username, deptId);
            // 校验手机号唯一
//            validateMobileUnique(id, mobile);
            // 校验邮箱唯一
            validateEmailUnique(id, email);
            // 校验部门处于开启状态
            deptService.validateDeptList(CollectionUtils.singleton(deptId));
            // 校验岗位处于开启状态
            postService.validatePostList(postIds);
            return user;
        });
    }

    @VisibleForTesting
    AdminUserDO validateUserExists(Long id) {
        if (id == null) {
            return null;
        }
        AdminUserDO user = userMapper.selectById(id);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        return user;
    }

    @VisibleForTesting
    void validateUsernameUnique(Long id, String username, Long deptId) {
        if (StrUtil.isBlank(username)) {
            return;
        }
        DeptDO deptDO = deptService.getDept(deptId);
        AdminUserDO user = userMapper.selectByUsername(username + "@" + deptDO.getOrgCode());
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_USERNAME_EXISTS);
        }
        if (!user.getId().equals(id)) {
            throw exception(USER_USERNAME_EXISTS);
        }
    }

    @VisibleForTesting
    void validateEmailUnique(Long id, String email) {
        if (StrUtil.isBlank(email)) {
            return;
        }
        AdminUserDO user = userMapper.selectByEmail(email);
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_EMAIL_EXISTS);
        }
        if (!user.getId().equals(id)) {
            throw exception(USER_EMAIL_EXISTS);
        }
    }

    @VisibleForTesting
    void validateMobileUnique(Long id, String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return;
        }
        AdminUserDO user = userMapper.selectByMobile(mobile);
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_MOBILE_EXISTS);
        }
        if (!user.getId().equals(id)) {
            throw exception(USER_MOBILE_EXISTS);
        }
    }

    /**
     * 校验旧密码
     *
     * @param id          用户 id
     * @param oldPassword 旧密码
     */
    @VisibleForTesting
    void validateOldPassword(Long id, String oldPassword) {
        AdminUserDO user = userMapper.selectById(id);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        if (!isPasswordMatch(oldPassword, user.getPassword())) {
            throw exception(USER_PASSWORD_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 添加事务，异常则回滚所有导入
    public UserImportRespVO importUserList(List<UserImportExcelVO> importUsers, boolean isUpdateSupport) {
        // 1.1 参数校验
        if (CollUtil.isEmpty(importUsers)) {
            throw exception(USER_IMPORT_LIST_IS_EMPTY);
        }
        // 1.2 初始化密码不能为空
        String initPassword = configApi.getConfigValueByKey(USER_INIT_PASSWORD_KEY);
        if (StrUtil.isEmpty(initPassword)) {
            throw exception(USER_IMPORT_INIT_PASSWORD);
        }

        // 2. 遍历，逐个创建 or 更新
        UserImportRespVO respVO = UserImportRespVO.builder().createUsernames(new ArrayList<>())
                .updateUsernames(new ArrayList<>()).failureUsernames(new LinkedHashMap<>()).build();
        importUsers.forEach(importUser -> {
            // 2.1.1 校验字段是否符合要求
            try {
                ValidationUtils.validate(BeanUtils.toBean(importUser, UserSaveReqVO.class).setPassword(initPassword));
            } catch (ConstraintViolationException ex) {
                respVO.getFailureUsernames().put(importUser.getUsername(), ex.getMessage());
                return;
            }
            // 2.1.2 校验，判断是否有不符合的原因
            try {
                validateUserForCreateOrUpdate(null, null, importUser.getMobile(), importUser.getEmail(),
                        importUser.getDeptId(), null);
            } catch (ServiceException ex) {
                respVO.getFailureUsernames().put(importUser.getUsername(), ex.getMessage());
                return;
            }

            // 2.2.1 判断如果不存在，在进行插入
            AdminUserDO existUser = userMapper.selectByUsername(importUser.getUsername());
            if (existUser == null) {
                userMapper.insert(BeanUtils.toBean(importUser, AdminUserDO.class)
                        .setPassword(encodePassword(initPassword)).setPostIds(new HashSet<>())); // 设置默认密码及空岗位编号数组
                respVO.getCreateUsernames().add(importUser.getUsername());
                return;
            }
            // 2.2.2 如果存在，判断是否允许更新
            if (!isUpdateSupport) {
                respVO.getFailureUsernames().put(importUser.getUsername(), USER_USERNAME_EXISTS.getMsg());
                return;
            }
            AdminUserDO updateUser = BeanUtils.toBean(importUser, AdminUserDO.class);
            updateUser.setId(existUser.getId());
            userMapper.updateById(updateUser);
            respVO.getUpdateUsernames().add(importUser.getUsername());
        });
        return respVO;
    }

    @Override
    public List<AdminUserDO> getUserListByStatus(Integer status) {
        return userMapper.selectListByStatus(status);
    }

    @Override
    public boolean isPasswordMatch(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 对密码进行加密
     *
     * @param password 密码
     * @return 加密后的密码
     */
    private String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }

    @Override
    public void updateCurrentUserPassword(UserCurrentUpdatePasswordReqVO reqVO) {
        // 查询当前登录用户
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        if (loginUser == null) {
            throw exception(USER_NOT_EXISTS);
        }
        // 获取用户信息
        Long userId = loginUser.getId();
        AdminUserDO user = userMapper.selectById(userId);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }

        // 校验旧密码的正确性
        if (!passwordEncoder.matches(reqVO.getOldPassword(), user.getPassword())) {
            throw exception(USER_PASSWORD_FAILED);
        }

        // 更新用户密码
        userMapper.updateById(AdminUserDO.builder()
                .id(userId)
                .isReset(true)
                .password(encodePassword(reqVO.getNewPassword()))
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = RedisKeyConstants.USER_ROLE_ID_LIST,
            allEntries = true) // allEntries 清空所有缓存
    public void relatedRoles(UserRelatedRoleReqVO reqVO) {
        //遍历用户列表，插入用户角色关联表
        for (Long userId : reqVO.getUserIds()) {
            // 查询用户是否已关联此角色 已关联的不变
            UserRoleDO userRole = userRoleMapper.selectOne(new LambdaQueryWrapper<UserRoleDO>()
                    .eq(UserRoleDO::getUserId, userId)
                    .eq(UserRoleDO::getRoleId, reqVO.getRoleId()).last("limit 1"));
            if (userRole == null) {
                UserRoleDO userRoleDO = new UserRoleDO();
                userRoleDO.setUserId(userId);
                userRoleDO.setRoleId(reqVO.getRoleId());
                userRoleMapper.insert(userRoleDO);
            }
        }
    }

    @Override
    public CommonResult<PageResult<UserRespVO>> getUserPageVo(UserPageReqVO pageReqVO) {
        // 创建分页对象
        Page<UserRespVO> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        // 只能查询当前用户所在机构及子机构的用户列表
        Long loginUserDeptId = SecurityFrameworkUtils.getLoginUserDeptId();
        pageReqVO.getDeptIdList().add(loginUserDeptId);
        pageReqVO.getDeptIdList().addAll(deptService.getChildDeptList(Collections.singleton(loginUserDeptId)).stream().map(DeptDO::getId).toList());
        // 执行自定义分页查询
        IPage<UserRespVO> pageResult = userMapper.selectUserPage(page, pageReqVO);

        // 返回分页结果
        return CommonResult.success(new PageResult<>(pageResult.getRecords(), pageResult.getTotal()));
    }

    @Override
    @SuppressWarnings("DuplicatedCode")
    public Integer cleanTestUser(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = userMapper.deleteByCreateTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }

    @Override
    public void deleteUserBatch(List<Long> ids) {
        // 不校验直接删除
        // 2.1 删除用户
        userMapper.deleteByIds(ids);
        for (Long userId : ids) {
            // 2.2 删除用户关联数据
            userRoleMapper.deleteListByUserId(userId);
            // 2.2 删除用户岗位
            userPostMapper.deleteByUserId(userId);
            // 2.3 删除用户详情信息
            usersDetailMapper.deleteById(userId);
        }

    }

    @Override
    public PageResult<UserSelectRespVO> userSelect(UserSelectReqVO userSelectReqVO) {
        PageResult<UserSelectRespVO> pageResult = new PageResult<>();
        // 部门选择业务员用的下拉框：1.机构下所有用户 2.没有设置过部门的用户
        PageResult<AdminUserDO> userDOPage = userMapper.selectPage(userSelectReqVO, new LambdaQueryWrapper<AdminUserDO>()
                .eq(AdminUserDO::getDeptId, userSelectReqVO.getDeptId())
                .eq(StringUtils.isNotEmpty(userSelectReqVO.getRealName()), AdminUserDO::getRealName, userSelectReqVO.getRealName())
                .eq(StringUtils.isNotEmpty(userSelectReqVO.getUsername()), AdminUserDO::getUsername, userSelectReqVO.getUsername())
                .eq(AdminUserDO::getStatus, CommonStatusEnum.ENABLE.getStatus())
                .and(w -> w.isNull(AdminUserDO::getBusinessDeptId).or()
                .eq(AdminUserDO::getBusinessDeptId, "")));
        pageResult.setTotal(userDOPage.getTotal());
        List<AdminUserDO> userDOList = userDOPage.getList();
        if (CollUtil.isNotEmpty(userDOList)) {
            List<UserSelectRespVO> list = new ArrayList<>();
            for (AdminUserDO user : userDOList) {
                UserSelectRespVO vo = new UserSelectRespVO();
                vo.setId(user.getId());
                vo.setNickname(user.getNickname());
                vo.setUsername(user.getUsername());
                vo.setRealName(user.getRealName());
                // 机构名称查询
                vo.setDeptName(deptService.getDept(user.getDeptId()).getName());
                // 角色名称查询
                UserRoleDO userRole = userRoleMapper.selectOne(new LambdaQueryWrapper<UserRoleDO>()
                        .eq(UserRoleDO::getUserId, user.getId()).last("limit 1"));
                if (userRole != null) {
                    RoleDO roleDO = roleMapper.selectById(userRole.getRoleId());
                    if (roleDO != null) {
                        vo.setRoleName(roleDO.getName());
                    }
                }
                list.add(vo);
            }
            pageResult.setList(list);
        }
        return pageResult;
    }

    @Override
    public PageResult<DeptSalesmanRespVO> getSalesman(Integer pageSize, Integer pageNo, Long id) {
        PageResult<DeptSalesmanRespVO> pageResult = new PageResult<>();
        List<DeptSalesmanRespVO> voList = new ArrayList<>();
        Page<AdminUserDO> page = userMapper.selectPage(new Page<>(pageNo, pageSize),new LambdaQueryWrapper<AdminUserDO>()
                .eq(AdminUserDO::getBusinessDeptId, id)
                .eq(AdminUserDO::getStatus, CommonStatusEnum.ENABLE.getStatus()));
        if (CollUtil.isNotEmpty(page.getRecords())) {
            for (AdminUserDO userDO : page.getRecords()) {
                DeptSalesmanRespVO vo = new DeptSalesmanRespVO();
                vo.setId(userDO.getId());
                vo.setUsername(userDO.getUsername());
                vo.setRealName(userDO.getRealName());
                vo.setMobile(userDO.getMobile());
                vo.setIdCard(userDO.getIdCard());
                voList.add(vo);
            }
        }
        pageResult.setTotal(page.getTotal());
        pageResult.setList(voList);
        return pageResult;
    }

    @Override
    public void removeSalesman(Long id) {
        AdminUserDO userDO = userMapper.selectById(id);
        userDO.setBusinessDeptId(null);
        userMapper.updateById(userDO);
    }

    @Override
    public void addSalesman(UserBatchReqVO reqVO) {
        if (CollUtil.isNotEmpty(reqVO.getIds())) {
            for (Long id : reqVO.getIds()) {
                AdminUserDO userDO = userMapper.selectById(id);
                if (userDO.getBusinessDeptId() != null) {
                    throw new ServiceException(500, userDO.getUsername() + "该用户已存在业务部门，请勿重复添加！");
                }
                userDO.setBusinessDeptId(reqVO.getDeptId());
                userMapper.updateById(userDO);
            }
        }
    }

    @Override
    public void updateSalesman(UserBatchReqVO reqVO) {
        if (CollUtil.isNotEmpty(reqVO.getIds())) {
            // 先查询部门下旧业务员
            List<AdminUserDO> userDOList = userMapper.selectList(new LambdaQueryWrapper<AdminUserDO>()
                    .eq(AdminUserDO::getBusinessDeptId, reqVO.getDeptId()));
            List<Long> ids = new ArrayList<>();
            if (CollUtil.isNotEmpty(userDOList)) {
                ids = userDOList.stream().map(AdminUserDO::getId).toList();
            }
            for (Long id : reqVO.getIds()) {
                AdminUserDO userDO = userMapper.selectById(id);
                if (userDO.getBusinessDeptId() != null && !userDO.getBusinessDeptId().equals(reqVO.getDeptId())) {
                    throw new ServiceException(500, userDO.getUsername() + "该用户已存在业务部门，请勿重复添加！");
                }
                userDO.setBusinessDeptId(reqVO.getDeptId());
                userMapper.updateById(userDO);
                if (CollUtil.isNotEmpty(ids)) {
                    ids.remove(id);
                }
            }
            if (CollUtil.isNotEmpty(ids)) {
                userMapper.update(new AdminUserDO().setBusinessDeptId(null), new LambdaQueryWrapper<AdminUserDO>()
                        .in(AdminUserDO::getId, ids));
            }
        }
    }

    @Override
    public UserPersonalInfoRespVO getPersonalInfo() {
        // 获取当前登录用户
        Long loginUserId = WebFrameworkUtils.getLoginUserId();
        AdminUserDO user = userMapper.selectById(loginUserId);
        if (user == null) {
            throw new ServiceException(500, "用户不存在");
        }

        UserPersonalInfoRespVO respVO = new UserPersonalInfoRespVO();
        respVO.setId(user.getId());
        respVO.setNickname(user.getNickname());

        // 查询部门信息
        if (user.getDeptId() != null) {
            DeptDO dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                respVO.setDeptId(dept.getId());
                respVO.setDeptName(dept.getOrgShortname());
                respVO.setInstitutionalBalance(dept.getInstitutionalBalance());
                respVO.setBusinessTypeId(dept.getBusinessTypeId());

                // 翻译财务业务类型
                respVO.setBusinessTypeName(translateBusinessType(String.valueOf(dept.getBusinessTypeId())));
            }
        }

        return respVO;
    }

    /**
     * 翻译财务业务类型
     *
     * @param businessTypeId 业务类型ID
     * @return 业务类型名称
     */
    private String translateBusinessType(String businessTypeId) {
        if (StrUtil.isBlank(businessTypeId)) {
            return null;
        }
        switch (businessTypeId) {
            case "151":
                return "预付款";
            case "152":
                return "垫资";
            default:
                return businessTypeId;
        }
    }
}
