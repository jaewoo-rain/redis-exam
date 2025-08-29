package hello.redis.basic;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/redis")
@RequiredArgsConstructor
public class RedisDemoController {

    private final StringRedisTemplate redis; // 스프링이 자동으로 만들어둔 Bean

    // SET key value
    // 예: /redis/set?key=name&value=jaewoo
    @GetMapping("/set")
    public String set(@RequestParam String key,
                      @RequestParam String value,
                      @RequestParam(required = false) Long ttlSec) {
        if (ttlSec != null) {
            redis.opsForValue().set(key, value, Duration.ofSeconds(ttlSec)); // TTL 부여
        } else {
            redis.opsForValue().set(key, value);
        }
        return "OK";
    }

    // GET key
    // 예: /redis/get?key=name
    @GetMapping("/get")
    public String get(@RequestParam String key) {
        return redis.opsForValue().get(key);
    }
}
