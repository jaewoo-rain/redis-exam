package hello.redis.redis_abstract.greet;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/greet")
public class GreetController {

    private final GreetService svc;

    /** 조회 (캐시 활용) */
    @GetMapping("/{id}")
    public String get(@PathVariable Long id) {
        long t0 = System.currentTimeMillis();
        String value = svc.getProfile(id);
        long took = System.currentTimeMillis() - t0;
        return "value=" + value + " (took " + took + "ms)";
    }

    /** 저장 + 캐시 즉시 반영 */
    @PostMapping("/cache")
    public String saveAndCache(@RequestBody ProfileRequest req) {
        String v = svc.saveAndCache(req.id(), req.value());
        return "saved=" + v;
    }

    /** 저장만 */
    @PostMapping
    public String saveOnly(@RequestBody ProfileRequest req){
        String v = svc.saveOnly(req.id(), req.value());
        return "saved=" + v;
    }

    /** 업데이트(캐시 비우기 전략) */
    @PatchMapping("/{id}/evict")
    public String updateEvict(@PathVariable Long id, @RequestBody ProfileRequest req) {
        svc.updateProfileEvict(id, req.value());
        return "updated (cache evicted)";
    }

    /** 업데이트(캐시 바로 갱신 전략) */
    @PatchMapping("/{id}/put")
    public String updatePut(@PathVariable Long id, @RequestBody ProfileRequest req) {
        String v = svc.updateProfilePut(id, req.value());
        return "updated+cached=" + v;
    }

    /** 삭제(+캐시 제거) */
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        svc.delete(id);
        return "deleted";
    }

    /** 전체 삭제 */
    @DeleteMapping
    public String deleteAllCache(){
        svc.deleteAllCache();
        return "deleteAll";
    }
}
