package hello.redis.redis_generic.member;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class GenericMemberProfileService {

    private final GenericMemberProfileRepository repo;

    /** 저장: 기본 TTL 10분 */
    public void save(MemberProfileDto dto) {
        repo.save(dto, Duration.ofMinutes(10));
    }

    /** 조회: 캐시에 없으면 null 리턴 */
    public MemberProfileDto get(Long id) {
        return repo.findById(id);
    }

    /** 캐시 무효화 */
    public void evict(Long id) {
        repo.delete(id);
    }

    /** TTL 연장 */
    public void refreshTtl(Long id) {
        repo.expire(id, Duration.ofMinutes(10));
    }
}
