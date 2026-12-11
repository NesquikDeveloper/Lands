// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database.redis.listener;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import lombok.Getter;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.logging.Level;

@Getter
public class RedisListener {

    private final RedisDatabase redis;
    private final JedisPubSub pubSub;

    private final String[] channels;

    public RedisListener(JedisPubSub pubSub, String... channels) {
        this.redis = Lands.getRedis();

        this.pubSub = pubSub;

        this.channels = channels;
    }

    public void load() {
        redis.registerSubscriber(pubSub);
        try {
            while (redis.isAvailable() && !Thread.currentThread().isInterrupted()) {
                try (Jedis jedis = redis.getPool().getResource()) {
                    jedis.subscribe(pubSub, channels);
                } catch (RuntimeException ex) {
                    if (redis.isAvailable()) Lands.getLogger().warning("Redis subscription disconnected; retrying.");
                }
                if (!redis.isAvailable()) break;
                try { Thread.sleep(1000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); break; }
            }
        } finally { redis.unregisterSubscriber(pubSub); }
    }
}
