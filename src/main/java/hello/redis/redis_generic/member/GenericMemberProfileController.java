package hello.redis.redis_generic.member;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class GenericMemberProfileController {

    private final GenericMemberProfileService service;

    /** 저장 */
    @PostMapping
    public ResponseEntity<Void> save(@RequestBody MemberProfileDto dto) {
        service.save(dto);
        return ResponseEntity.ok().build();
    }

    /** 조회 */
    @GetMapping("/{id}")
    public ResponseEntity<MemberProfileDto> get(@PathVariable Long id) {
        MemberProfileDto dto = service.get(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    /** 캐시 무효화 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> evict(@PathVariable Long id) {
        service.evict(id);
        return ResponseEntity.ok().build();
    }

    /** TTL 연장 */
    @PostMapping("/{id}/refresh-ttl")
    public ResponseEntity<Void> refreshTtl(@PathVariable Long id) {
        service.refreshTtl(id);
        return ResponseEntity.ok().build();
    }
}
