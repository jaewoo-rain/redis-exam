package hello.redis.basic;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/hash")
@RequiredArgsConstructor
public class HashDemoController {

    private final StringRedisTemplate redis;

    // HSET
    @PostMapping("/set")
    public String set(@RequestParam String key,
                      @RequestParam String field,
                      @RequestParam String value) {
        HashOperations<String, Object, Object> ops = redis.opsForHash();
        ops.put(key, field, value);
        return "HSET OK";
    }

    // HGETALL
    @GetMapping("/all")
    public Map<Object, Object> all(@RequestParam String key) {
        return redis.opsForHash().entries(key);
    }
}
