package hello.redis.redis_generic.member_profile;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

// Redis 접근 레포
@Repository
@RequiredArgsConstructor
public class MemberProfileCacheRepository {
    private final RedisTemplate<String, Object> redis;
    private static final String K = "member:profile:";

    public MemberProfileDto get(Long id) {
        Object v = redis.opsForValue().get(K + id);
        return v == null ? null : (MemberProfileDto) v;
    }

    public void put(MemberProfileDto dto, Duration ttl) {
        redis.opsForValue().set(K + dto.id(), dto, ttl);
    }

    public void evict(Long id) {
        redis.delete(K + id);
    }
}
