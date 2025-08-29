package hello.redis.redis_type.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class NotificationQueueRepository {

    private final RedisTemplate<String, NotificationEvent> notificationEventTemplate;
    private String qKey() { return "sf:queue:notification"; }

    // 생산자
    public void enqueue(NotificationEvent event) {
        notificationEventTemplate.opsForList().leftPush(qKey(), event);
    }

    // 소비자(블로킹 POP with timeout)
    public NotificationEvent dequeueBlocking(long timeoutSeconds) {
        return notificationEventTemplate.opsForList()
                .rightPop(qKey(), Duration.ofSeconds(timeoutSeconds));
    }
}
