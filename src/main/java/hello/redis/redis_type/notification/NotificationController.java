package hello.redis.redis_type.notification;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /** POST /api/notifications  : 큐에 이벤트 넣기 */
    @PostMapping
    public ResponseEntity<NotificationEvent> publish(@Valid @RequestBody NotificationEventRequest body) {
        NotificationEvent enqueued = notificationService.publish(body);
        return ResponseEntity.ok(enqueued);
    }

    /**
     * GET /api/notifications/poll?timeoutSec=10  : 블로킹으로 하나 꺼내기
     * timeoutSec 기본 10초 (필요시 조절)
     */
    @GetMapping("/poll")
    public ResponseEntity<NotificationEvent> poll(
            @RequestParam(name = "timeoutSec", defaultValue = "10") long timeoutSec
    ) {
        NotificationEvent event = notificationService.poll(timeoutSec);
        if (event == null) return ResponseEntity.noContent().build(); // 타임아웃
        return ResponseEntity.ok(event);
    }
}
