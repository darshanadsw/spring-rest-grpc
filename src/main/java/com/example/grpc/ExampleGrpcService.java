package com.example.grpc;

import com.example.api.v1.model.Item;
import com.example.grpc.api.v1.CreateItemRequest;
import com.example.grpc.api.v1.ExampleServiceGrpc;
import com.example.grpc.api.v1.GetItemRequest;
import com.example.grpc.api.v1.ItemList;
import com.example.grpc.api.v1.ListItemsRequest;
import com.example.service.ItemService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

/**
 * gRPC service implementing the proto-generated ExampleService (spec-first).
 */
@GrpcService
public class ExampleGrpcService extends ExampleServiceGrpc.ExampleServiceImplBase {

    private final ItemService itemService;
    private final GrpcConversionService grpcConversion;

    public ExampleGrpcService(ItemService itemService, GrpcConversionService grpcConversion) {
        this.itemService = itemService;
        this.grpcConversion = grpcConversion;
    }

    @Override
    public void getItem(GetItemRequest request, StreamObserver<com.example.grpc.api.v1.Item> responseObserver) {
        try {
            UUID id = UUID.fromString(request.getId());
            itemService.findById(id)
                    .map(grpcConversion::toProto)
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
    public void createItem(CreateItemRequest request, StreamObserver<com.example.grpc.api.v1.Item> responseObserver) {
        Item created = itemService.create(request.getName(), request.hasDescription() ? request.getDescription() : null);
        responseObserver.onNext(grpcConversion.toProto(created));
        responseObserver.onCompleted();
    }

    @Override
    public void listItems(ListItemsRequest request, StreamObserver<ItemList> responseObserver) {
        int limit = request.getLimit() > 0 ? request.getLimit() : 20;
        int offset = request.getOffset() >= 0 ? request.getOffset() : 0;
        com.example.api.v1.model.ItemList restList = itemService.list(limit, offset);
        responseObserver.onNext(grpcConversion.toProtoItemList(restList));
        responseObserver.onCompleted();
    }
}
