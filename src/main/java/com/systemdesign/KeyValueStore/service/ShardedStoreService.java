package com.systemdesign.KeyValueStore.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import com.systemdesign.KeyValueStore.model.Store;

@Service
public class ShardedStoreService {
    private static final RowMapper<Store> STORE_ROW_MAPPER = (rs, rowNum) -> {
        Store store = new Store();
        store.setKey(rs.getString("store_key"));
        store.setValue(rs.getBytes("store_value"));
        store.setTtl(rs.getLong("store_ttl"));
        return store;
    };

    private final JdbcTemplate shard1JdbcTemplate;
    private final JdbcTemplate shard2JdbcTemplate;
    private final ShardRoutingService shardRoutingService;

    public ShardedStoreService(
            @Qualifier("shard1JdbcTemplate") JdbcTemplate shard1JdbcTemplate,
            @Qualifier("shard2JdbcTemplate") JdbcTemplate shard2JdbcTemplate,
            ShardRoutingService shardRoutingService) {
        this.shard1JdbcTemplate = shard1JdbcTemplate;
        this.shard2JdbcTemplate = shard2JdbcTemplate;
        this.shardRoutingService = shardRoutingService;
    }

    public Store get(String key) {
        ShardRoutingService.Shard shard = shardRoutingService.getShardForKey(key);
        JdbcTemplate jdbcTemplate = getJdbcTemplateForShard(shard);

        long now = System.currentTimeMillis();
        String sql = "SELECT store_key, store_value, store_ttl FROM store WHERE store_key = ? AND store_ttl > ?";

        List<Store> stores = jdbcTemplate.query(sql, STORE_ROW_MAPPER, key, now);
        return stores.isEmpty() ? null : stores.get(0);
    }

    public Store put(String key, String value, Long ttl) {
        ShardRoutingService.Shard shard = shardRoutingService.getShardForKey(key);
        JdbcTemplate jdbcTemplate = getJdbcTemplateForShard(shard);
        
        // Calculate TTL
        if (ttl == null) {
            ttl = 3600000L; // 1 hour in milliseconds
        }
        long expiryTime = System.currentTimeMillis() + ttl;
        
        // UPSERT using ON DUPLICATE KEY UPDATE
        String upsertSql = """
            INSERT INTO store (store_key, store_value, store_ttl)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                store_value = VALUES(store_value),
                store_ttl = VALUES(store_ttl)
            """;
        jdbcTemplate.update(upsertSql, key, value.getBytes(StandardCharsets.UTF_8), expiryTime);
        
        // Return the saved store
        Store store = new Store();
        store.setKey(key);
        store.setValue(value.getBytes(StandardCharsets.UTF_8));
        store.setTtl(expiryTime);
        return store;
    }

    public Store del(String key) {
        ShardRoutingService.Shard shard = shardRoutingService.getShardForKey(key);
        JdbcTemplate jdbcTemplate = getJdbcTemplateForShard(shard);
        
        // Soft delete by setting TTL to -1
        String sql = "UPDATE store SET store_value = ?, store_ttl = ? WHERE store_key = ?";
        jdbcTemplate.update(sql, new byte[0], -1L, key);

        Store store = new Store();
        store.setKey(key);
        store.setValue(new byte[0]);
        store.setTtl(-1L);
        return store;
    }

    private JdbcTemplate getJdbcTemplateForShard(ShardRoutingService.Shard shard) {
        return switch (shard) {
            case SHARD1 -> shard1JdbcTemplate;
            case SHARD2 -> shard2JdbcTemplate;
        };
    }
}
