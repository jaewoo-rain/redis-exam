package hello.redis.redis_abstract.member;

import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class MemberService {

    // 가짜 DB
    private final ConcurrentHashMap<Long, Member> store = new ConcurrentHashMap<>();

    /** 조회: 캐시에 없으면 store에서 읽고 캐시에 저장 */
    @Cacheable(cacheNames = "memberById", key = "#id", unless = "#result == null")
    public Member getMember(Long id) {
        // DB 조회 흉내 (1초 지연)
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        return store.get(id);
    }

    /** 저장: store + 캐시 동시에 반영 */
    @CachePut(cacheNames = "memberById", key = "#member.id")
    public Member save(Member member) {
        store.put(member.getId(), member);
        return member; // 이 객체가 그대로 Redis에 JSON으로 저장됨
    }

    /** 삭제: store + 캐시에서 제거 */
    @CacheEvict(cacheNames = "memberById", key = "#id")
    public void delete(Long id) {
        store.remove(id);
    }
}
