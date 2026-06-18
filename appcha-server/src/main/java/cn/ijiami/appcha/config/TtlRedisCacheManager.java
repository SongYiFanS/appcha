package cn.ijiami.appcha.config;

import cn.ijiami.appcha.constant.StrConstant;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.util.StringUtils;

import java.time.Duration;

public class TtlRedisCacheManager extends RedisCacheManager {

    public TtlRedisCacheManager(RedisCacheWriter cacheWriter, RedisCacheConfiguration defaultCacheConfiguration) {
        super(cacheWriter, defaultCacheConfiguration);
    }

    /**
     * 针对@Cacheable设置缓存过期时间
     * @param name
     * @param cacheConfig
     * @return
     */
    @Override
    protected RedisCache createRedisCache(String name, RedisCacheConfiguration cacheConfig) {
        String delimiter = "";
        if(name.contains(StrConstant.STR_EQUAL)){
            delimiter = "=";
        }else {
            delimiter = "#";
        }
        String[] array = StringUtils.delimitedListToStringArray(name, delimiter);
        name = array[0];
        // 解析TTL
        if (array.length > 1) {
            long ttl = Long.parseLong(array[1]);
            if(StrConstant.STR_EQUAL.equals(delimiter)){
                cacheConfig = cacheConfig.entryTtl(Duration.ofSeconds(ttl));
            }else if(StrConstant.STR_POUND.equals(delimiter)){
                // 注意单位我此处用的是天，而非毫秒
                cacheConfig = cacheConfig.entryTtl(Duration.ofDays(ttl));
            }
        }
        return super.createRedisCache(name, cacheConfig);
    }

}
