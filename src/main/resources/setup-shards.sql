-- Create tables in both shards
-- Run this script in both shard1 and shard2 databases

CREATE TABLE IF NOT EXISTS store (
    store_key VARCHAR(255) NOT NULL PRIMARY KEY,
    store_value LONGBLOB,
    store_ttl BIGINT
);

-- Create index for key and ttl queries
CREATE INDEX IF NOT EXISTS idx_store_key_ttl ON store (store_key, store_ttl);
