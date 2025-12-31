package com.systemdesign.KeyValueStore.dto;

import lombok.Data;

@Data
public class StoreDto {
    private String key;
    private byte[] value;
    private String valueString;
    private Long ttl;
}
