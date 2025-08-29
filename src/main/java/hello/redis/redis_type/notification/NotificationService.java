package hello.redis.redis_type.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationQueueRepository queueRepository;

    // 데모용 ID 생성기 (운영에선 DB 시퀀스/UUID/Snowflake 등 사용)
    private final AtomicLong idGen = new AtomicLong();

    /** 알림 이벤트 큐에 넣기 */
    public NotificationEvent publish(NotificationEventRequest req) {
        NotificationEvent event = new NotificationEvent(
                idGen.incrementAndGet(),
                req.userId(),
                req.type(),
                req.payload()
        );
        queueRepository.enqueue(event);
        return event;
    }

    /** 블로킹으로 하나 꺼내기 (timeoutSeconds 동안 대기) */
    public NotificationEvent poll(long timeoutSeconds) {
        return queueRepository.dequeueBlocking(timeoutSeconds);
    }
}
