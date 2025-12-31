package com.systemdesign.KeyValueStore.service;

import org.springframework.stereotype.Service;

@Service
public class ShardRoutingService {

    public enum Shard {
        SHARD1, SHARD2
    }

    /**
     * Routes a key to the appropriate shard based on the first character
     * a-m -> shard1
     * n-z -> shard2
     */
    public Shard getShardForKey(String key) {
        if (key == null || key.isEmpty()) {
            return Shard.SHARD1; // default to shard1
        }

        char firstChar = Character.toLowerCase(key.charAt(0));
        
        if (firstChar >= 'a' && firstChar <= 'm') {
            return Shard.SHARD1;
        } else if (firstChar >= 'n' && firstChar <= 'z') {
            return Shard.SHARD2;
        } else {
            // For non-alphabetic characters, default to shard1
            return Shard.SHARD1;
        }
    }

    /**
     * Gets the database name for the given shard
     */
    public String getDatabaseName(Shard shard) {
        return switch (shard) {
            case SHARD1 -> "shard1";
            case SHARD2 -> "shard2";
        };
    }
}
