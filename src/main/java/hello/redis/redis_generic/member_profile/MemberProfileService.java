package hello.redis.redis_generic.member_profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

// 서비스: 캐시 어사이드 구현
@Service
@RequiredArgsConstructor
public class MemberProfileService {
    private final MemberProfileJpaRepository db;
    private final MemberProfileCacheRepository cache;
    private static final Duration TTL = Duration.ofMinutes(10);
    private final MemberProfileJpaRepository memberProfileJpaRepository;

    /** 읽기: Redis → miss면 DB → Redis 저장 */
    @Transactional(readOnly = true)
    public MemberProfileDto get(Long id) {
        MemberProfileDto cached = cache.get(id);
        if (cached != null) return cached;

        // 느린 작업 흉내 (DB 조회라고 가정)
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        MemberProfile e = db.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("not found: " + id));

        MemberProfileDto dto = new MemberProfileDto(e.getId(), e.getNickname(), e.getLevel());
        cache.put(dto, TTL);
        return dto;
    }

    /** 생성/수정: DB 변경 → 캐시 무효화(또는 최신값 재저장) */
    @Transactional
    public MemberProfileDto update(Long id, String nickname, int level) {
        MemberProfile e = db.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        e.setNickname(nickname);
        e.setLevel(level);
        // DB 저장 완료 후
        cache.evict(id); // 다음 조회 시 새로 적재
        // 선택: cache.put(new DTO, TTL); // 즉시 워밍
        return new MemberProfileDto(e.getId(), e.getNickname(), e.getLevel());
    }

    /** 삭제: DB 삭제 → 캐시 삭제 */
    @Transactional
    public void delete(Long id) {
        db.deleteById(id);
        cache.evict(id);
    }

    @Transactional
    public Long save(MemberProfile memberProfile){
        MemberProfile save = memberProfileJpaRepository.save(memberProfile);
        return save.getId();
    }
}
