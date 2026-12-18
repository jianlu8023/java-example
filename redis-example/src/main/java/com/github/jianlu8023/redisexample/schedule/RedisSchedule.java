package com.github.jianlu8023.redisexample.schedule;

import com.github.jianlu8023.redisexample.redis.utils.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.*;
import org.slf4j.*;

import java.util.*;
import java.util.concurrent.*;

@Component
public class RedisSchedule {
    private static final Logger L = LoggerFactory.getLogger(RedisSchedule.class);

    private RedisTemplateUtils redisTemplateUtils;

    @Autowired
    public void setRedisTemplateUtils(RedisTemplateUtils redisTemplateUtils) {
        this.redisTemplateUtils = redisTemplateUtils;
    }

    /**
     * 本地记录已写入的 key（含写入时间戳），用于读取后清理已过期项，避免无界增长
     */
    private final Map<String, Long> keys = new ConcurrentHashMap<>();

    /**
     * 写入 key 的 TTL（秒），与 RedisSchedule.write 保持一致
     */
    private static final long TTL_SECONDS = 600L;

    @Scheduled(cron = "*/30 * * * * *")
    void read() {
        long now = System.currentTimeMillis();
        keys.forEach((key, writeTime) -> {
            String value = redisTemplateUtils.get(key);
            L.info("from redis read key {} value {}", key, value);
            // 已过期的 key 从本地记录中移除（redis 侧 TTL 到期会自动删除）
            if (now - writeTime > TTL_SECONDS * 1000) {
                keys.remove(key);
            }
        });
    }

    @Scheduled(cron = "*/10 * * * * *")
    void write() {
        String key = UUID.randomUUID().toString();
        L.info("set key {} to redis", key);
        redisTemplateUtils.set(key, UUID.randomUUID().toString(), TTL_SECONDS);
        keys.put(key, System.currentTimeMillis());
    }

}


