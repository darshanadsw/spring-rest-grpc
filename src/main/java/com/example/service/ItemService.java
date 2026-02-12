package com.example.service;

import com.example.api.v1.model.Item;
import com.example.api.v1.model.ItemList;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory item store shared by REST and gRPC (spec-first implementations).
 */
@Service
public class ItemService {

    private final Map<UUID, Item> store = new ConcurrentHashMap<>();

    public Item create(String name, String description) {
        UUID id = UUID.randomUUID();
        Item item = new Item()
                .id(id)
                .name(name)
                .description(description)
                .createdAt(OffsetDateTime.now());
        store.put(id, item);
        return item;
    }

    public boolean delete(UUID id) {
        return store.remove(id) != null;
    }

    public Optional<Item> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public ItemList list(int limit, int offset) {
        List<Item> all = new ArrayList<>(store.values());
        int total = all.size();
        int from = Math.min(offset, total);
        int to = Math.min(offset + limit, total);
        List<Item> page = from < to ? all.subList(from, to) : List.of();
        return new ItemList().items(page).total(total);
    }

    public Optional<Item> update(UUID id, String name, String description) {
        Item existing = store.get(id);
        if (existing == null) return Optional.empty();
        String desc = description != null ? description : (existing.getDescription() == null ? null : existing.getDescription().orElse(null));
        Item updated = new Item()
                .id(existing.getId())
                .name(name != null ? name : existing.getName())
                .description(desc)
                .createdAt(existing.getCreatedAt());
        store.put(id, updated);
        return Optional.of(updated);
    }
}
