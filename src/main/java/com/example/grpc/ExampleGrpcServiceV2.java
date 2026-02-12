package com.example.grpc;

import com.example.api.v1.model.Item;
import com.example.grpc.api.v2.CreateItemRequest;
import com.example.grpc.api.v2.ExampleServiceGrpc;
import com.example.grpc.api.v2.GetItemRequest;
import com.example.grpc.api.v2.ItemList;
import com.example.grpc.api.v2.ListItemsRequest;
import com.example.service.ItemService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

/**
 * gRPC v2 service (breaking: item_id/summary). Implements proto-generated ExampleServiceImplBase for api.v2.
 */
@GrpcService
public class ExampleGrpcServiceV2 extends ExampleServiceGrpc.ExampleServiceImplBase {

    private final ItemService itemService;
    private final GrpcConversionService grpcConversion;

    public ExampleGrpcServiceV2(ItemService itemService, GrpcConversionService grpcConversion) {
        this.itemService = itemService;
        this.grpcConversion = grpcConversion;
    }

    @Override
    public void getItem(GetItemRequest request, StreamObserver<com.example.grpc.api.v2.Item> responseObserver) {
        try {
            UUID id = UUID.fromString(request.getItemId());
            itemService.findById(id)
                    .map(grpcConversion::toProtoV2)
                    .ifPresentOrElse(
                            responseObserver::onNext,
                            () -> responseObserver.onError(io.grpc.Status.NOT_FOUND.withDescription("Item not found").asException())
                    );
        } catch (IllegalArgumentException e) {
            responseObserver.onError(io.grpc.Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asException());
        }
        responseObserver.onCompleted();
    }

    @Override
    public void createItem(CreateItemRequest request, StreamObserver<com.example.grpc.api.v2.Item> responseObserver) {
        String summary = request.hasSummary() ? request.getSummary() : null;
        Item created = itemService.create(request.getName(), summary);
        responseObserver.onNext(grpcConversion.toProtoV2(created));
        responseObserver.onCompleted();
    }

    @Override
    public void listItems(ListItemsRequest request, StreamObserver<ItemList> responseObserver) {
        int limit = request.getLimit() > 0 ? request.getLimit() : 20;
        int offset = request.getOffset() >= 0 ? request.getOffset() : 0;
        com.example.api.v1.model.ItemList restList = itemService.list(limit, offset);
        responseObserver.onNext(grpcConversion.toProtoItemListV2(restList));
        responseObserver.onCompleted();
    }
}
