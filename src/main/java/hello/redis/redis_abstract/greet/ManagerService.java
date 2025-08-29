package hello.redis.redis_abstract.greet;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class ManagerService {

    private final StringRedisTemplate redis;

    public Set<String> getAllKeys() {
        return redis.keys("memberById*"); // prefix 검색
    }

    public String getValue(String key) {
        return redis.opsForValue().get(key);
    }

}
