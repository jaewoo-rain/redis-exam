package hello.redis.redis_generic.notification;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class GenericNotificationService {

    private final GenericNotificationRepository repo;
    private final AtomicLong idGen = new AtomicLong(0); // 단순 id generator (실제 운영에선 UUID/DB 시퀀스 권장)

    /** 알림 생성 → 큐 적재 + 캐시에 보관 */
    public NotificationEvent create(Long userId, String type, String payload) {
        NotificationEvent ev = new NotificationEvent(idGen.incrementAndGet(), userId, type, payload);

        // 큐에 적재
        repo.enqueue(ev);
        // 캐시 저장 (예: 10분 유지)
        repo.cacheEvent(ev, Duration.ofMinutes(10));

        return ev;
    }

    /** 소비자: 큐에서 꺼내 처리 */
    public NotificationEvent poll(long timeoutSec) {
        return repo.dequeue(timeoutSec);
    }

    /** 알림 캐시 조회 */
    public NotificationEvent getCached(Long id) {
        return repo.getCachedEvent(id);
    }
}
