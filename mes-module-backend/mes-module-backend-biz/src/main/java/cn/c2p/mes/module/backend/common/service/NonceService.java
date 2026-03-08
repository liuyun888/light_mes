package cn.c2p.mes.module.backend.common.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author lyk
 */
@Service
public class NonceService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 校验流水号唯一性，并存储到 Redis
    public boolean isNonceUnique(String nonce, boolean isTransactional) {
        // 设置键的过期时间为5分钟
        if (isTransactional) {
            // 办理类接口，需要校验唯一性
            Boolean success = redisTemplate.opsForValue().setIfAbsent(nonce, "1", 5, TimeUnit.MINUTES);
            return success != null && success;
        } else {
            // 查询类接口，只用于日志，不需要校验唯一性
            // 可以选择记录日志，具体实现根据需求
            return true;
        }
    }
}
