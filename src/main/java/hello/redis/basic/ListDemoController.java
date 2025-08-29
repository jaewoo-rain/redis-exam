package hello.redis.basic;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/list")
@RequiredArgsConstructor
public class ListDemoController {

    private final StringRedisTemplate redis;

    // LPUSH
    @PostMapping("/push")
    public String push(@RequestParam String key, @RequestParam String value) {
        redis.opsForList().leftPush(key, value);
        return "PUSH OK";
    }

    // LRANGE
    @GetMapping("/range")
    public List<String> range(@RequestParam String key) {
        return redis.opsForList().range(key, 0, -1);
    }
}
