package io.reference.cost.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.cost.domain.ItemCostView;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class CostCacheService {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public CostCacheService(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public Optional<ItemCostView> get(int clubNbr, int itemNbr) {
        String json = redis.opsForValue().get(key(clubNbr, itemNbr));
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, ItemCostView.class));
        } catch (JsonProcessingException exception) {
            return Optional.empty();
        }
    }

    public void put(ItemCostView view) {
        try {
            redis.opsForValue().set(
                    key(view.clubNbr(), view.itemNbr()),
                    objectMapper.writeValueAsString(view),
                    Duration.ofMinutes(15));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public void evict(int clubNbr, int itemNbr) {
        redis.delete(key(clubNbr, itemNbr));
    }

    private static String key(int clubNbr, int itemNbr) {
        return "cost:club:" + clubNbr + ":" + itemNbr + ":v1";
    }
}
