// server/src/main/java/com/flashsale/queue/QueueManager.java

package com.flashsale.queue;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class QueueManager {

    private final StringRedisTemplate redisTemplate;

    private static final String QUEUE_WAITING_KEY = "flashsale:queue:waiting:%d";
    private static final String QUEUE_ALLOWED_KEY = "flashsale:queue:allowed:%d";
    private static final Duration ALLOWED_TTL = Duration.ofMinutes(5);

    public QueueManager(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean enqueue(Long productId, Long userId) {
        String key = String.format(QUEUE_WAITING_KEY, productId);
        long timestamp = System.currentTimeMillis();
        Boolean added = redisTemplate.opsForZSet().addIfAbsent(key, String.valueOf(userId), timestamp);
        return Boolean.TRUE.equals(added);
    }

    public Long getQueueRank(Long productId, Long userId) {
        String key = String.format(QUEUE_WAITING_KEY, productId);
        return redisTemplate.opsForZSet().rank(key, String.valueOf(userId));
    }

    public boolean isAllowed(Long productId, Long userId) {
        String key = String.format(QUEUE_ALLOWED_KEY, productId);
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, String.valueOf(userId)));
    }

    public Set<Long> popNextBatch(Long productId, int batchSize) {
        String waitingKey = String.format(QUEUE_WAITING_KEY, productId);
        Set<ZSetOperations.TypedTuple<String>> popped = redisTemplate.opsForZSet().popMin(waitingKey, batchSize);
        if (popped == null || popped.isEmpty()) return Set.of();

        return popped.stream()
                .map(tuple -> Long.parseLong(tuple.getValue()))
                .collect(Collectors.toSet());
    }

    public void allowUsers(Long productId, Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) return;
        String allowedKey = String.format(QUEUE_ALLOWED_KEY, productId);
        String[] userIdsArray = userIds.stream().map(String::valueOf).toArray(String[]::new);
        
        redisTemplate.opsForSet().add(allowedKey, userIdsArray);
        redisTemplate.expire(allowedKey, ALLOWED_TTL);
    }
}