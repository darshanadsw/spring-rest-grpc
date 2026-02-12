package com.example.rest;

import com.example.api.v1.ItemsApiDelegate;
import com.example.api.v1.model.CreateItemRequest;
import com.example.api.v1.model.Item;
import com.example.api.v1.model.ItemList;
import com.example.api.v1.model.UpdateItemRequest;
import com.example.service.ItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implementation of the OpenAPI-generated ItemsApiDelegate (spec-first).
 * The generated ItemsApiController delegates all calls to this bean.
 */
@Component
public class ItemsApiDelegateImpl implements ItemsApiDelegate {

    private final ItemService itemService;

    public ItemsApiDelegateImpl(ItemService itemService) {
        this.itemService = itemService;
    }

    @Override
    public ResponseEntity<Item> createItem(CreateItemRequest createItemRequest) {
        String desc = createItemRequest.getDescription() == null ? null : createItemRequest.getDescription().orElse(null);
        Item created = itemService.create(createItemRequest.getName(), desc);
        return ResponseEntity.status(201).body(created);
    }

    @Override
    public ResponseEntity<Void> deleteItem(UUID id) {
        if (itemService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Item> getItem(UUID id) {
        return itemService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<ItemList> listItems(Integer limit, Integer offset) {
        int lim = limit != null ? limit : 20;
        int off = offset != null ? offset : 0;
        ItemList list = itemService.list(lim, off);
        return ResponseEntity.ok(list);
    }

    @Override
    public ResponseEntity<Item> updateItem(UUID id, UpdateItemRequest updateItemRequest) {
        String desc = updateItemRequest.getDescription() == null ? null : updateItemRequest.getDescription().orElse(null);
        return itemService.update(id, updateItemRequest.getName(), desc)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
