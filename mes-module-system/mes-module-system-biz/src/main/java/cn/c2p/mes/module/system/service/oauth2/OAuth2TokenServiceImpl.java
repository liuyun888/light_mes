package cn.c2p.mes.module.system.service.oauth2;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.c2p.mes.framework.common.enums.UserTypeEnum;
import cn.c2p.mes.framework.common.exception.enums.GlobalErrorCodeConstants;
import cn.c2p.mes.framework.common.pojo.PageResult;
import cn.c2p.mes.framework.common.util.date.DateUtils;
import cn.c2p.mes.framework.common.util.object.BeanUtils;
import cn.c2p.mes.framework.security.core.LoginUser;
import cn.c2p.mes.framework.tenant.core.context.TenantContextHolder;
import cn.c2p.mes.framework.tenant.core.util.TenantUtils;
import cn.c2p.mes.module.system.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import cn.c2p.mes.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.c2p.mes.module.system.dal.dataobject.oauth2.OAuth2ClientDO;
import cn.c2p.mes.module.system.dal.dataobject.oauth2.OAuth2RefreshTokenDO;
import cn.c2p.mes.module.system.dal.dataobject.user.AdminUserDO;
import cn.c2p.mes.module.system.dal.mysql.oauth2.OAuth2AccessTokenMapper;
import cn.c2p.mes.module.system.dal.mysql.oauth2.OAuth2RefreshTokenMapper;
import cn.c2p.mes.module.system.dal.redis.oauth2.OAuth2AccessTokenRedisDAO;
import cn.c2p.mes.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static cn.c2p.mes.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.c2p.mes.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * OAuth2.0 Token Service 实现类
 *
 * @author lyk
 */
@Service
public class OAuth2TokenServiceImpl implements OAuth2TokenService {

    /**
     * 会话无操作超时时间（分钟）
     */
    private static final long INACTIVITY_TIMEOUT_MINUTES = 15;

    /**
     * Redis中活动标记的键前缀
     */
    private static final String ACTIVITY_KEY_PREFIX = "oauth2:token:active:";

    @Resource
    private OAuth2AccessTokenMapper oauth2AccessTokenMapper;
    @Resource
    private OAuth2RefreshTokenMapper oauth2RefreshTokenMapper;

    @Resource
    private OAuth2AccessTokenRedisDAO oauth2AccessTokenRedisDAO;

    @Resource
    private OAuth2ClientService oauth2ClientService;
    @Resource
    @Lazy // 懒加载，避免循环依赖
    private AdminUserService adminUserService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO createAccessToken(Long userId, Integer userType, String clientId, List<String> scopes) {
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        // 创建刷新令牌
        OAuth2RefreshTokenDO refreshTokenDO = createOAuth2RefreshToken(userId, userType, clientDO, scopes);
        // 创建访问令牌
        OAuth2AccessTokenDO accessTokenDO = createOAuth2AccessToken(refreshTokenDO, clientDO);
        // 标记为活跃状态
        markTokenAsActive(accessTokenDO.getAccessToken());
        return accessTokenDO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO refreshAccessToken(String refreshToken, String clientId) {
        // 查询访问令牌
        OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(refreshToken);
        if (refreshTokenDO == null) {
            throw exception0(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "无效的刷新令牌");
        }

        // 校验 Client 匹配
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        if (ObjectUtil.notEqual(clientId, refreshTokenDO.getClientId())) {
            throw exception0(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "刷新令牌的客户端编号不正确");
        }

        // 移除相关的访问令牌
        List<OAuth2AccessTokenDO> accessTokenDOs = oauth2AccessTokenMapper.selectListByRefreshToken(refreshToken);
        if (CollUtil.isNotEmpty(accessTokenDOs)) {
            oauth2AccessTokenMapper.deleteByIds(convertSet(accessTokenDOs, OAuth2AccessTokenDO::getId));
            oauth2AccessTokenRedisDAO.deleteList(convertSet(accessTokenDOs, OAuth2AccessTokenDO::getAccessToken));
            // 删除活动记录
            for (OAuth2AccessTokenDO token : accessTokenDOs) {
                stringRedisTemplate.delete(ACTIVITY_KEY_PREFIX + token.getAccessToken());
            }
        }

        // 已过期的情况下，删除刷新令牌
        if (DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
            oauth2RefreshTokenMapper.deleteById(refreshTokenDO.getId());
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "刷新令牌已过期");
        }

        // 创建访问令牌
        OAuth2AccessTokenDO accessTokenDO = createOAuth2AccessToken(refreshTokenDO, clientDO);
        // 标记为活跃状态
        markTokenAsActive(accessTokenDO.getAccessToken());
        return accessTokenDO;
    }

    @Override
    public OAuth2AccessTokenDO getAccessToken(String accessToken) {
        // 优先从 Redis 中获取
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenRedisDAO.get(accessToken);
        if (accessTokenDO != null) {
            return accessTokenDO;
        }

        // 获取不到，从 MySQL 中获取访问令牌
        accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        if (accessTokenDO == null) {
            // 特殊：从 MySQL 中获取刷新令牌。原因：解决部分场景不方便刷新访问令牌场景
            // 例如说，积木报表只允许传递 token，不允许传递 refresh_token，导致无法刷新访问令牌
            // 再例如说，前端 WebSocket 的 token 直接跟在 url 上，无法传递 refresh_token
            OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(accessToken);
            if (refreshTokenDO != null && !DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
                accessTokenDO = convertToAccessToken(refreshTokenDO);
            }
        }

        // 如果在 MySQL 存在，则往 Redis 中写入
        if (accessTokenDO != null && !DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            oauth2AccessTokenRedisDAO.set(accessTokenDO);
        }
        return accessTokenDO;
    }

    @Override
    public OAuth2AccessTokenDO checkAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = getAccessToken(accessToken);
        if (accessTokenDO == null) {
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "访问令牌不存在");
        }
        if (DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "访问令牌已过期");
        }
        // 检查令牌是否已被标记为活跃
        String activityKey = ACTIVITY_KEY_PREFIX + accessToken;
        Boolean isActive = stringRedisTemplate.hasKey(activityKey);

        if (isActive == null || !isActive) {
            // 如果Redis中找不到活动标记，说明已经超时
            removeAccessToken(accessToken);
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "会话因无操作已超时，请重新登录");
        }

        // 续期活动标记
        markTokenAsActive(accessToken);
        return accessTokenDO;
    }

    /**
     * 标记令牌为活跃状态
     *
     * @param accessToken 访问令牌
     */
    private void markTokenAsActive(String accessToken) {
        String activityKey = ACTIVITY_KEY_PREFIX + accessToken;
        stringRedisTemplate.opsForValue().set(
                activityKey,
                "1",  // 使用简单的值标记活跃状态
                INACTIVITY_TIMEOUT_MINUTES,
                TimeUnit.MINUTES
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO removeAccessToken(String accessToken) {
        // 删除访问令牌
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        if (accessTokenDO == null) {
            return null;
        }
        oauth2AccessTokenMapper.deleteById(accessTokenDO.getId());
        oauth2AccessTokenRedisDAO.delete(accessToken);
        // 删除Redis中的活动标记
        stringRedisTemplate.delete(ACTIVITY_KEY_PREFIX + accessToken);
        // 删除刷新令牌
        oauth2RefreshTokenMapper.deleteByRefreshToken(accessTokenDO.getRefreshToken());
        return accessTokenDO;
    }


    @Override
    public PageResult<OAuth2AccessTokenDO> getAccessTokenPage(OAuth2AccessTokenPageReqVO reqVO) {
        // 顺便清理已过期但未被移除的令牌
        cleanupExpiredTokensInPage(reqVO);
        return oauth2AccessTokenMapper.selectPage(reqVO);
    }

    /**
     * 在分页查询时顺便清理过期令牌
     * 这种方式避免了使用定时任务，利用正常业务流程清理过期数据
     */
    private void cleanupExpiredTokensInPage(OAuth2AccessTokenPageReqVO reqVO) {
        try {
            LocalDateTime now = LocalDateTime.now();
            // 查询部分过期的令牌（不用全部查询，避免数据量大时影响性能）
            reqVO.setExpiresTime(now); // 只查询已过期的
            PageResult<OAuth2AccessTokenDO> expiredPage = oauth2AccessTokenMapper.selectPage(reqVO);

            if (CollUtil.isNotEmpty(expiredPage.getList())) {
                Set<Long> expiredIds = convertSet(expiredPage.getList(), OAuth2AccessTokenDO::getId);
                oauth2AccessTokenMapper.deleteByIds(expiredIds);

                // 清理Redis中对应的缓存
                Set<String> expiredTokenStrings = convertSet(expiredPage.getList(), OAuth2AccessTokenDO::getAccessToken);
                oauth2AccessTokenRedisDAO.deleteList(expiredTokenStrings);

                // 清理Redis中的活动标记
                for (String token : expiredTokenStrings) {
                    stringRedisTemplate.delete(ACTIVITY_KEY_PREFIX + token);
                }

                // 清理关联的刷新令牌
                Set<String> refreshTokens = convertSet(expiredPage.getList(), OAuth2AccessTokenDO::getRefreshToken);
                if (CollUtil.isNotEmpty(refreshTokens)) {
                    for (String refreshToken : refreshTokens) {
                        if (StrUtil.isNotEmpty(refreshToken)) {
                            oauth2RefreshTokenMapper.deleteByRefreshToken(refreshToken);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 忽略清理过程中的异常，不影响正常业务
        }
    }

    private OAuth2AccessTokenDO createOAuth2AccessToken(OAuth2RefreshTokenDO refreshTokenDO, OAuth2ClientDO clientDO) {
        OAuth2AccessTokenDO accessTokenDO = new OAuth2AccessTokenDO().setAccessToken(generateAccessToken())
                .setUserId(refreshTokenDO.getUserId()).setUserType(refreshTokenDO.getUserType())
                .setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType()))
                .setClientId(clientDO.getClientId()).setScopes(refreshTokenDO.getScopes())
                .setRefreshToken(refreshTokenDO.getRefreshToken())
                .setExpiresTime(LocalDateTime.now().plusSeconds(clientDO.getAccessTokenValiditySeconds()));
        accessTokenDO.setTenantId(TenantContextHolder.getTenantId()); // 手动设置租户编号，避免缓存到 Redis 的时候，无对应的租户编号
        oauth2AccessTokenMapper.insert(accessTokenDO);
        // 记录到 Redis 中
        oauth2AccessTokenRedisDAO.set(accessTokenDO);
        return accessTokenDO;
    }

    private OAuth2RefreshTokenDO createOAuth2RefreshToken(Long userId, Integer userType, OAuth2ClientDO clientDO, List<String> scopes) {
        OAuth2RefreshTokenDO refreshToken = new OAuth2RefreshTokenDO().setRefreshToken(generateRefreshToken())
                .setUserId(userId).setUserType(userType)
                .setClientId(clientDO.getClientId()).setScopes(scopes)
                .setExpiresTime(LocalDateTime.now().plusSeconds(clientDO.getRefreshTokenValiditySeconds()));
        oauth2RefreshTokenMapper.insert(refreshToken);
        return refreshToken;
    }

    private OAuth2AccessTokenDO convertToAccessToken(OAuth2RefreshTokenDO refreshTokenDO) {
        OAuth2AccessTokenDO accessTokenDO = BeanUtils.toBean(refreshTokenDO, OAuth2AccessTokenDO.class)
                .setAccessToken(refreshTokenDO.getRefreshToken());
        TenantUtils.execute(refreshTokenDO.getTenantId(),
                        () -> accessTokenDO.setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType())));
        return accessTokenDO;
    }

    /**
     * 加载用户信息，方便 {@link cn.c2p.mes.framework.security.core.LoginUser} 获取到昵称、部门等信息
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 用户信息
     */
    private Map<String, String> buildUserInfo(Long userId, Integer userType) {
        if (userType.equals(UserTypeEnum.ADMIN.getValue())) {
            AdminUserDO user = adminUserService.getUser(userId);
            return MapUtil.builder(LoginUser.INFO_KEY_NICKNAME, user.getNickname())
                    .put(LoginUser.INFO_KEY_DEPT_ID, StrUtil.toStringOrNull(user.getDeptId())).build();
        } else if (userType.equals(UserTypeEnum.MEMBER.getValue())) {
            // 注意：按需实现
            return Collections.emptyMap();
        }else if (userType.equals(UserTypeEnum.BACKEND_ADMIN.getValue())) {
            // 注意：按需实现 todo
            return Collections.emptyMap();
        }else if (userType.equals(UserTypeEnum.BACKEND_MEMBER.getValue())) {
            // 注意：按需实现
            return Collections.emptyMap();
        }
        return null;
    }

    private static String generateAccessToken() {
        return IdUtil.fastSimpleUUID();
    }

    private static String generateRefreshToken() {
        return IdUtil.fastSimpleUUID();
    }

}
