package com.minecraft.lands.core.backend.database.redis.message;

import com.minecraft.lands.core.Lands;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final String channel;

    public void send() {
        Lands.getRedis().publish(channel, Lands.GSON.toJson(this));
    }
}
