package hello.redis.redis_generic.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class GenericNotificationRepository {

    private final RedisTemplate<String, Object> redis;
    private static final String QUEUE_KEY = "queue:notification";
    private static final String CACHE_KEY_PREFIX = "notification:";

    /** 큐에 이벤트 추가 (생산자) */
    public void enqueue(NotificationEvent event) {
        redis.opsForList().leftPush(QUEUE_KEY, event);
    }

    /** 큐에서 이벤트 꺼내기 (소비자) - 없으면 timeout까지 블로킹 */
    public NotificationEvent dequeue(long timeoutSeconds) {
        Object obj = redis.opsForList().rightPop(QUEUE_KEY, Duration.ofSeconds(timeoutSeconds));
        return obj == null ? null : (NotificationEvent) obj;
    }

    /** 캐시: 알림 이벤트 단건 저장 (TTL 지정) */
    public void cacheEvent(NotificationEvent event, Duration ttl) {
        String key = CACHE_KEY_PREFIX + event.id();
        redis.opsForValue().set(key, event, ttl);
    }

    /** 캐시에서 조회 */
    public NotificationEvent getCachedEvent(Long id) {
        Object obj = redis.opsForValue().get(CACHE_KEY_PREFIX + id);
        return obj == null ? null : (NotificationEvent) obj;
    }

    /** 캐시 삭제 */
    public void evictCachedEvent(Long id) {
        redis.delete(CACHE_KEY_PREFIX + id);
    }
}
