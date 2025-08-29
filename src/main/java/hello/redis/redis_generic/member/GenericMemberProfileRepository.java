package hello.redis.redis_generic.member;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class GenericMemberProfileRepository {

    private final RedisTemplate<String, Object> redis;
    private static final String PREFIX = "member:profile:";

    /** 캐시에 저장 (엔트리별 TTL 지정 가능) */
    public void save(MemberProfileDto dto, Duration ttl) {
        String key = PREFIX + dto.id();
        redis.opsForValue().set(key, dto, ttl);
    }

    /** 캐시 조회 */
    public MemberProfileDto findById(Long id) {
        Object obj = redis.opsForValue().get(PREFIX + id);
        return obj == null ? null : (MemberProfileDto) obj;
    }

    /** 캐시 삭제 */
    public void delete(Long id) {
        redis.delete(PREFIX + id);
    }

    /** TTL 확인 */
    public Long ttl(Long id) {
        return redis.getExpire(PREFIX + id);
    }

    /** TTL 연장 */
    public boolean expire(Long id, Duration ttl) {
        Boolean ok = redis.expire(PREFIX + id, ttl);
        return Boolean.TRUE.equals(ok);
    }
}
