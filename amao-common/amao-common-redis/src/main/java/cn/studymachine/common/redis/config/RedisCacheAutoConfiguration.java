package cn.studymachine.common.redis.config;

import cn.studymachine.common.redis.manager.PlusSpringCacheManager;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

/**
 * 仅在应用配置 amao.redis.cache.enabled=true 时启用基于 Redisson 的 Spring Cache。
 * Sa-Token 会话由独立自动配置接入 Redisson 客户端。
 */
@AutoConfiguration(beforeName = "org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration")
@ConditionalOnProperty(prefix = "amao.redis.cache", name = "enabled", havingValue = "true")
@EnableCaching
public class RedisCacheAutoConfiguration {

    /**
     * 使用共享客户端建立业务缓存，应用已有缓存管理器时交由应用管理。
     *
     * @param redissonClient 共享 Redisson 客户端
     * @return 支持过期时间的缓存管理器
     */
    @Bean
    @ConditionalOnMissingBean(CacheManager.class)
    public CacheManager cacheManager(RedissonClient redissonClient) {
        return new PlusSpringCacheManager(redissonClient);
    }
}
