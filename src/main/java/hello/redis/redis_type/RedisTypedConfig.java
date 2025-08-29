package hello.redis.redis_type;

import hello.redis.redis_type.member_profile.MemberProfileDto;
import hello.redis.redis_type.notification.NotificationEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;


@Configuration
public class RedisTypedConfig {

    @Bean
    public RedisTemplate<String, NotificationEvent> notificationEventTemplate(RedisConnectionFactory cf) {
        var t = new RedisTemplate<String, NotificationEvent>();
        t.setConnectionFactory(cf);
        t.setKeySerializer(new StringRedisSerializer());
        t.setValueSerializer(new Jackson2JsonRedisSerializer<>(NotificationEvent.class));
        // List 등에 object로 들어갈 때도 value serializer 사용됨
        t.afterPropertiesSet();
        return t;
    }

    @Bean
    public RedisTemplate<String, MemberProfileDto> memberProfileTemplate(RedisConnectionFactory cf) {
        var t = new RedisTemplate<String, MemberProfileDto>();
        t.setConnectionFactory(cf);
        t.setKeySerializer(new StringRedisSerializer());
        t.setValueSerializer(new Jackson2JsonRedisSerializer<>(MemberProfileDto.class));
        t.afterPropertiesSet();
        return t;
    }
}
