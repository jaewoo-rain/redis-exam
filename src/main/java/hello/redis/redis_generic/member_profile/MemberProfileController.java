package hello.redis.redis_generic.member_profile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/member-profile")
@RequiredArgsConstructor
@Slf4j
public class MemberProfileController {

    private final MemberProfileService service;

    /** 캐시 어사이드 READ:
     *  1) Redis 조회 → miss면 DB 조회 → Redis에 저장 → 반환
     */
    @GetMapping("/{id}")
    public ResponseEntity<String> get(@PathVariable Long id) {

        long t0 = System.currentTimeMillis();
        MemberProfileDto dto = service.get(id);
        long took = System.currentTimeMillis() - t0;
        String result =  "value=" + dto.nickname() + " (took " + took + "ms)";

        return result == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(result);
    }

    /** UPDATE:
     *  DB 업데이트 성공 → 관련 캐시 evict(또는 재저장)
     */
    @PutMapping("/{id}")
    public ResponseEntity<MemberProfileDto> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMemberProfileRequest body
    ) {
        MemberProfileDto updated = service.update(id, body.nickname(), body.level());
        return ResponseEntity.ok(updated);
    }

    /** DELETE:
     *  DB 삭제 → 캐시 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public Long save(@RequestBody MemberProfile memberProfile){
        log.info("nickname = {}",memberProfile.getNickname());
        return service.save(memberProfile);
    }

    // ---- 요청 바디 DTO ----
    public record UpdateMemberProfileRequest(
            @NotBlank String nickname,
            @Min(0) int level
    ) {}
}
