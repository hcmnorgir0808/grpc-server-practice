package com.example.grpcserverpractice.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class PostServiceImpl extends PostServiceGrpc.PostServiceImplBase {

    @Override
    public void getPost(GetPostRequest request, StreamObserver<PostResponse> responseObserver) {
        PostResponse response = PostResponse.newBuilder()
                .setId(request.getPostId())
                .setContent("dummy content for post " + request.getPostId())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
