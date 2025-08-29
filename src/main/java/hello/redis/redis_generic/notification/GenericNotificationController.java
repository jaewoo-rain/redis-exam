package hello.redis.redis_generic.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/generic/notifications")
@RequiredArgsConstructor
public class GenericNotificationController {

    private final GenericNotificationService service;

    /** 알림 생성 (큐에 넣고 캐시에도 저장) */
    @PostMapping
    public ResponseEntity<NotificationEvent> create(
            @RequestParam Long userId,
            @RequestParam String type,
            @RequestParam String payload) {
        NotificationEvent ev = service.create(userId, type, payload);
        return ResponseEntity.ok(ev);
    }

    /** 알림 큐에서 하나 꺼내오기 */
    @GetMapping("/poll")
    public ResponseEntity<NotificationEvent> poll(
            @RequestParam(defaultValue = "5") long timeoutSec) {
        NotificationEvent ev = service.poll(timeoutSec);
        return ev == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(ev);
    }

    /** 캐시 조회 */
    @GetMapping("/{id}")
    public ResponseEntity<NotificationEvent> getCached(@PathVariable Long id) {
        NotificationEvent ev = service.getCached(id);
        return ev == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(ev);
    }
}
