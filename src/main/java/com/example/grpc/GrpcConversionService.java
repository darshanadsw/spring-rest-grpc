package com.example.grpc;

import com.example.api.v1.model.Item;
import com.example.api.v1.model.ItemList;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Converts REST (OpenAPI) models to gRPC (proto) messages.
 */
@Component
public class GrpcConversionService {

    public com.example.grpc.api.v1.Item toProto(Item rest) {
        if (rest == null) return null;
        com.example.grpc.api.v1.Item.Builder b = com.example.grpc.api.v1.Item.newBuilder()
                .setId(rest.getId().toString())
                .setName(rest.getName());
        String desc = rest.getDescription() == null ? null : rest.getDescription().orElse(null);
        if (desc != null) b.setDescription(desc);
        if (rest.getCreatedAt() != null) b.setCreatedAt(rest.getCreatedAt().toString());
        return b.build();
    }

    public com.example.grpc.api.v1.ItemList toProtoItemList(ItemList rest) {
        if (rest == null) return com.example.grpc.api.v1.ItemList.getDefaultInstance();
        return com.example.grpc.api.v1.ItemList.newBuilder()
                .addAllItems(rest.getItems().stream().map(this::toProto).collect(Collectors.toList()))
                .setTotal(rest.getTotal() != null ? rest.getTotal() : 0)
                .build();
    }

    /** v2 breaking: Item uses item_id and summary. */
    public com.example.grpc.api.v2.Item toProtoV2(Item rest) {
        if (rest == null) return null;
        com.example.grpc.api.v2.Item.Builder b = com.example.grpc.api.v2.Item.newBuilder()
                .setItemId(rest.getId().toString())
                .setName(rest.getName());
        String desc = rest.getDescription() == null ? null : rest.getDescription().orElse(null);
        if (desc != null) b.setSummary(desc);
        if (rest.getCreatedAt() != null) b.setCreatedAt(rest.getCreatedAt().toString());
        return b.build();
    }

    public com.example.grpc.api.v2.ItemList toProtoItemListV2(ItemList rest) {
        if (rest == null) return com.example.grpc.api.v2.ItemList.getDefaultInstance();
        return com.example.grpc.api.v2.ItemList.newBuilder()
                .addAllItems(rest.getItems().stream().map(this::toProtoV2).collect(Collectors.toList()))
                .setTotal(rest.getTotal() != null ? rest.getTotal() : 0)
                .build();
    }
}
