package hello.redis.redis_type.member_profile;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MemberProfileSnapshotRepository {

    private final RedisTemplate<String, MemberProfileDto> memberProfileTemplate;

    private String key(long memberId) { return "sf:member:snap:" + memberId; }
    private String verKey(long memberId) { return "sf:member:snap:ver:" + memberId; }

    // 스냅샷 저장(버전 증가)
    public void saveSnapshot(MemberProfileDto dto) {
        String k = key(dto.id());
        String vk = verKey(dto.id());

        // 파이프라인으로 1 RTT에 저장 + 버전 증가
        memberProfileTemplate.executePipelined((RedisCallback<Object>) con -> {
            var serKey = memberProfileTemplate.getStringSerializer().serialize(k);
            var serVk  = memberProfileTemplate.getStringSerializer().serialize(vk);
            var valSer = ((Jackson2JsonRedisSerializer<MemberProfileDto>)
                    memberProfileTemplate.getValueSerializer()).serialize(dto);
            con.set(serKey, valSer);
            con.incr(serVk);
            return null;
        });
    }

    // 버전 비교(낙관적 갱신용)
    public long currentVersion(long memberId) {
        String vk = verKey(memberId);
        Long v = memberProfileTemplate.opsForValue().increment(vk, 0); // INCRBY 0
        return v == null ? 0L : v;
    }
}
