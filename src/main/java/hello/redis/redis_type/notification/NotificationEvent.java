package hello.redis.redis_type.notification;

public record NotificationEvent(Long id, Long userId, String type, String payload) {}
