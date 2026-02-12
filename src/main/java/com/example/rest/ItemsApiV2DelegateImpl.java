package com.example.rest;

import com.example.api.v1.model.Item;
import com.example.api.v2.ItemsV2ApiDelegate;
import com.example.api.v2.model.CreateItemRequest;
import com.example.api.v2.model.ItemList;
import com.example.api.v2.model.UpdateItemRequest;
import com.example.service.ItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implementation of the OpenAPI-generated v2 ItemsV2ApiDelegate (breaking change: itemId/summary).
 * Reuses ItemService (v1 model) and maps to v2 response/request shapes.
 */
@Component
public class ItemsApiV2DelegateImpl implements ItemsV2ApiDelegate {

    private final ItemService itemService;

    public ItemsApiV2DelegateImpl(ItemService itemService) {
        this.itemService = itemService;
    }

    @Override
    public ResponseEntity<com.example.api.v2.model.Item> createItem(CreateItemRequest createItemRequest) {
        String summary = createItemRequest.getSummary() == null ? null : createItemRequest.getSummary().orElse(null);
        Item created = itemService.create(createItemRequest.getName(), summary);
        return ResponseEntity.status(201).body(toV2Item(created));
    }

    @Override
    public ResponseEntity<Void> deleteItem(UUID itemId) {
        if (itemService.delete(itemId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<com.example.api.v2.model.Item> getItem(UUID itemId) {
        return itemService.findById(itemId)
                .map(this::toV2Item)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<ItemList> listItems(Integer limit, Integer offset) {
        int lim = limit != null ? limit : 20;
        int off = offset != null ? offset : 0;
        var restList = itemService.list(lim, off);
        ItemList v2List = new ItemList()
                .items(restList.getItems().stream().map(this::toV2Item).toList())
                .total(restList.getTotal());
        return ResponseEntity.ok(v2List);
    }

    @Override
    public ResponseEntity<com.example.api.v2.model.Item> updateItem(UUID itemId, UpdateItemRequest updateItemRequest) {
        String summary = updateItemRequest.getSummary() == null ? null : updateItemRequest.getSummary().orElse(null);
        return itemService.update(itemId, updateItemRequest.getName(), summary)
                .map(this::toV2Item)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private com.example.api.v2.model.Item toV2Item(Item v1) {
        String summary = v1.getDescription() == null ? null : v1.getDescription().orElse(null);
        return new com.example.api.v2.model.Item()
                .itemId(v1.getId())
                .name(v1.getName())
                .summary(summary)
                .createdAt(v1.getCreatedAt());
    }
}
