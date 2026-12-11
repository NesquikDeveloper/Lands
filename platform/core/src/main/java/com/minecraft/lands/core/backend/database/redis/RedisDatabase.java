// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database.redis;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.Database;
import com.minecraft.lands.core.backend.database.DatabaseCredentials;
import com.minecraft.lands.core.util.list.JsonUtil;
import lombok.Getter;
import com.minecraft.lands.core.backend.database.StoreSettings;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;
import lombok.RequiredArgsConstructor;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Getter
@RequiredArgsConstructor
public class RedisDatabase implements Database {

    private final DatabaseCredentials credential;

    private volatile JedisPool pool;
    private final Set<redis.clients.jedis.JedisPubSub> subscribers = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public void registerSubscriber(redis.clients.jedis.JedisPubSub subscriber) { subscribers.add(subscriber); }
    public void unregisterSubscriber(redis.clients.jedis.JedisPubSub subscriber) { subscribers.remove(subscriber); }

    public RedisDatabase(boolean local) {
        this(DatabaseCredentials.builder().host(StoreSettings.get("LANDS_REDIS_HOST", "127.0.0.1"))
            .port(Integer.parseInt(StoreSettings.get("LANDS_REDIS_PORT", "6379")))
            .password(StoreSettings.get("LANDS_REDIS_PASSWORD", "")).build());
    }

    @Override
    public void load() {
        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(64);
        config.setMaxWait(java.time.Duration.ofSeconds(5));
        String password = credential.getPassword();
        try {
            pool = password == null || password.isEmpty()
                ? new JedisPool(config, credential.getHost(), credential.getPort(), 5000)
                : new JedisPool(config, credential.getHost(), credential.getPort(), 5000, password);
            try (Jedis jedis = pool.getResource()) { jedis.ping(); }
        } catch (RuntimeException ex) { unload(); throw new IllegalStateException("Redis connection failed; check LANDS_REDIS settings"); }
    }

    @Override
    public void unload() {
        JedisPool previous = pool;
        pool = null;
        for (redis.clients.jedis.JedisPubSub subscriber : subscribers) {
            try { if (subscriber.isSubscribed()) subscriber.unsubscribe(); } catch (RuntimeException ignored) {}
        }
        subscribers.clear();
        if (previous != null) previous.close();
    }

    private Set<String> scanKeys(Jedis jedis, String prefix) {
        Set<String> keys = new HashSet<>();
        String cursor = "0";
        ScanParams params = new ScanParams().match(prefix + "*").count(200);
        do { ScanResult<String> page = jedis.scan(cursor, params); keys.addAll(page.getResult()); cursor = page.getCursor(); }
        while (!"0".equals(cursor));
        return keys;
    }

    @Override
    public boolean isAvailable() {
        JedisPool current = pool;
        return current != null && !current.isClosed();
    }

    public boolean exists(String key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.exists(key);
        }
    }

    public void save(String key, Object object) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            Map<String, String> fields = JsonUtil.objectToMap(object);

            fields.values().removeIf(Objects::isNull);

            jedis.hmset(key, fields);
        }
    }

    public void saveDefault(String key, Object value) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            jedis.set(key, value.toString());
        }
    }

    public void saveDefault(String key, Object value, int expires) {
        try (Jedis jedis = pool.getResource()) {
            if (jedis.exists(key)) return;

            jedis.setex(key, expires, value.toString());
        }
    }

    public Object getDefault(String key) {
        try (Jedis jedis = pool.getResource()) {
            if (!jedis.exists(key)) return null;

            return jedis.get(key);
        }
    }

    public void update(String key, Object object) {
        try (Jedis jedis = pool.getResource()) {
            if (!jedis.exists(key)) return;

            Map<String, String> fields = JsonUtil.objectToMap(object);

            fields.values().removeIf(Objects::isNull);

            jedis.hmset(key, fields);
        }
    }

    /** Destructive global flush deliberately disabled. */
    @Deprecated
    public void flush() { throw new UnsupportedOperationException("Global Redis flush disabled"); }

    public void publish(String channel, String message) {
        try (Jedis jedis = pool.getResource()) {
            jedis.publish(channel, message);
        }
    }

    public void save(String key, Object object, int expire) {
        save(key, object);
        cache(key, expire);
    }

    public void delete(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.del(key);
        }
    }

    public void cache(String key, int seconds) {
        try (Jedis jedis = pool.getResource()) {
            jedis.expire(key, seconds);
        }
    }

    public void persist(String key) {
        try (Jedis jedis = pool.getResource()) {
            jedis.persist(key);
        }
    }

    public int ttl(String key) {
        try (Jedis jedis = pool.getResource()) {
            return (int) jedis.ttl(key);
        }
    }

    public void delete(String key, String... fields) {
        try (Jedis jedis = pool.getResource()) {
            jedis.hdel(key, fields);
        }
    }

    public <T> T load(String key, Class<T> tClass) {
        if (!exists(key)) return null;

        T t;

        try (Jedis jedis = pool.getResource()) {
            Map<String, String> fields = jedis.hgetAll(key);

            if (fields == null || fields.isEmpty()) return null;

            fields.values().removeIf(Objects::isNull);

            t = JsonUtil.mapToObject(fields, tClass);
        }

        return t;
    }

    public <T> List<T> loadAll(String key, Class<T> type) {
        List<T> list = new ArrayList<>();

        try (Jedis jedis = pool.getResource()) {
            Set<String> keys = scanKeys(jedis, key);

            if (keys == null || keys.isEmpty()) return list;

            for (String keyName : keys) {
                Map<String, String> fields = jedis.hgetAll(keyName);

                if (fields == null || fields.isEmpty()) continue;

                fields.values().removeIf(Objects::isNull);

                T object = JsonUtil.mapToObject(fields, type);

                if (object != null)
                    list.add(type.cast(object));
            }
        }

        return list;
    }

    public void removeAll(String key) {
        try (Jedis jedis = pool.getResource()) {
            Set<String> keys = scanKeys(jedis, key);

            if (keys.isEmpty()) return;

            keys.forEach(jedis::del);
        }
    }

    public int getNumberKeys(String key) {
        int count;

        try (Jedis jedis = pool.getResource()) {
            Set<String> members = jedis.smembers(key);

            count = members.size();

            return count;
        }
    }
}