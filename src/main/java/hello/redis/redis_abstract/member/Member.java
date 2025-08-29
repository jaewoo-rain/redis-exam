package hello.redis.redis_abstract.member;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor      // 역직렬화할 때 필요
@AllArgsConstructor
public class Member {
    private Long id;
    private String name;
    private int age;
}