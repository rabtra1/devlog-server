package ru.rabtra.devlogtelegram.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import ru.rabtra.devlogtelegram.enums.BotStatesEnum;

import java.time.Duration;

@Service
public class BotStateService {
    private final StringRedisTemplate redisTemplate;
    private static final String KEY_PREFIX = "bot:state:";
    private static final Integer TTL_MINS = 15;

    @Autowired
    public BotStateService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void setTempData(Long chatId, String key, String value, Integer ttl) {
        redisTemplate.opsForValue().set("temp:" + chatId + ":" + key, value, Duration.ofMinutes(ttl));
    }

    public void setTempData(Long chatId, String key, String value) {
        redisTemplate.opsForValue().set("temp:" + chatId + ":" + key, value);
    }

    public String getTempData(Long chatId, String key) {
        return redisTemplate.opsForValue().get("temp:" + chatId + ":" + key);
    }

    public void deleteTempData(Long chatId, String key) {
        redisTemplate.delete("temp:" + chatId + ":" + key);
    }

    public void setState(Long chatId, BotStatesEnum state) {
        redisTemplate.opsForValue().set(KEY_PREFIX + chatId, state.name(), Duration.ofMinutes(TTL_MINS));
    }

    public BotStatesEnum getState(Long chatId) {
        String state = redisTemplate.opsForValue().get(KEY_PREFIX + chatId);
        if (state == null) {
            return BotStatesEnum.DEFAULT;
        }
        return BotStatesEnum.valueOf(state);
    }

    public void deleteState(Long chatId) {
        redisTemplate.delete(KEY_PREFIX + chatId);
    }
}
