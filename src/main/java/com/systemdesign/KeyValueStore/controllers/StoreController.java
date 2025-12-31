package com.systemdesign.KeyValueStore.controllers;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.systemdesign.KeyValueStore.dto.StoreDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.systemdesign.KeyValueStore.model.Store;
import com.systemdesign.KeyValueStore.service.ShardedStoreService;

@RestController
public class StoreController {
    private final ShardedStoreService shardedStoreService;

    public StoreController(ShardedStoreService shardedStoreService) {
        this.shardedStoreService = shardedStoreService;
    }

    @GetMapping("/")
    public StoreDto get(@RequestParam String key) {
        Store store = shardedStoreService.get(key);
        return store != null ? convertToDto(store) : null;
    }

    @PostMapping("/")
    public StoreDto put(@RequestBody StoreDto store) {
        // Use valueString field directly for the service
        Store result = shardedStoreService.put(store.getKey(), store.getValueString(), store.getTtl());
        return convertToDto(result);
    }
    
    @DeleteMapping("/")
    public StoreDto del(@RequestParam String key) {
        Store store = shardedStoreService.del(key);
        return store != null ? convertToDto(store) : null;
    }

    private StoreDto convertToDto(Store store) {
        StoreDto dto = new StoreDto();
        dto.setKey(store.getKey());
        dto.setValue(store.getValue());
        // Convert byte[] to String for the response, handle null safely
        if (store.getValue() != null) {
            dto.setValueString(new String(store.getValue(), java.nio.charset.StandardCharsets.UTF_8));
        } else {
            dto.setValueString("");
        }
        dto.setTtl(store.getTtl());
        return dto;
    }
}
