package hello.redis.redis_type.notification;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationEventRequest(
        @NotNull Long userId,
        @NotBlank String type,
        @NotBlank String payload
) {}