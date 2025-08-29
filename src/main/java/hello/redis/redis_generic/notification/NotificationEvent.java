package hello.redis.redis_generic.notification;

public record NotificationEvent(Long id, Long userId, String type, String payload) {}
