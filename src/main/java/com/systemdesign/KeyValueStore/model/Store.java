package com.systemdesign.KeyValueStore.model;

import lombok.Data;

@Data
public class Store {
    private String key;
    private byte[] value;
    private Long ttl;
}
