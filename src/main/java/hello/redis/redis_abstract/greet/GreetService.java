package hello.redis.redis_abstract.greet;

import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class GreetService {

    // 가짜 DB
    private final ConcurrentHashMap<Long, String> store = new ConcurrentHashMap<>();

    /** 조회: 캐시에 없으면 느리게 읽고 캐시에 저장 */
    @Cacheable(cacheNames = "memberById", key = "#id", unless = "#result == null")
    public String getProfile(Long id) {
        // 느린 작업 흉내 (DB 조회라고 가정)
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        return store.get(id); // null이면 캐시 안 함(unless)
    }


    /** 저장 + 캐시 동기화: 저장 결과를 그대로 캐시에 넣음 */
    @CachePut(cacheNames = "memberById", key = "#id")
    public String saveAndCache(Long id, String value) {
        saveOnly(id, value);
        return value; // 이 리턴값이 캐시 값으로 저장됨
    }

    public String saveOnly(Long id, String value) {
        store.put(id, value);
        return value; // 이 리턴값이 캐시 값으로 저장됨
    }

    /** 업데이트: 저장 후 캐시 제거(다음 조회 때 재구축) */
    @CacheEvict(cacheNames = "memberById", key = "#id")
    public void updateProfileEvict(Long id, String value) {
        store.put(id, value);
    }

    /** 업데이트: 저장 후 캐시 즉시 갱신(히트 유지) */
    @CachePut(cacheNames = "memberById", key = "#id")
    public String updateProfilePut(Long id, String value) {
        store.put(id, value);
        return value;
    }

    /** 삭제: 데이터와 캐시 모두 제거 */
    @CacheEvict(cacheNames = "memberById", key = "#id")
    public void delete(Long id) {
        store.remove(id);
    }

    /** 전체 삭제 */
    @CacheEvict(cacheNames = "memberById", allEntries = true)
    public void deleteAllCache(){
    }

}
