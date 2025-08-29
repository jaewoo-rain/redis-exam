package hello.redis.redis_abstract;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.serializer.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

//@Configuration
//public class RedisCacheConfig {
//
//    @Bean
//    public CacheManager cacheManager(RedisConnectionFactory cf) {
//        // 1) 기본 캐시 설정 만들기
//        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofMinutes(10))   // 저장한 캐시 10분 지나면 자동 삭제
//                .disableCachingNullValues()         // null 값은 저장 안 함
//                .serializeKeysWith(
//                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
//                .serializeValuesWith(
//                        RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));
//
//        // 2) CacheManager 생성 (스프링 캐시의 총 관리자)
//        return RedisCacheManager.builder(cf)
//                .cacheDefaults(defaults)
//                .build();
//    }
//}

@Configuration
public class RedisCacheConfig {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory cf) {
        // 공통 기본 설정: JSON 직렬화 + null 캐싱 안 함 + prefix
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .computePrefixWith(name -> "sf:" + name + ":")
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // 캐시별 TTL
        Map<String, RedisCacheConfiguration> perCache = new HashMap<>();
        perCache.put("memberById", defaults.entryTtl(Duration.ofMinutes(5)));
        perCache.put("hotFeed",    defaults.entryTtl(Duration.ofSeconds(30)));
        perCache.put("memberList", defaults.entryTtl(Duration.ofMinutes(1)));
        perCache.put("searchResult", defaults.entryTtl(Duration.ofSeconds(45)));

        return RedisCacheManager.builder(cf)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(perCache)
                .build();
    }
}
