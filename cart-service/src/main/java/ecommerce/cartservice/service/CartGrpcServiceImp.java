package ecommerce.cartservice.service;

import ecommerce.cartservice.dto.CartItemDTO;
import ecommerce.grpc.cart.CartDTO;
import ecommerce.grpc.cart.CartGrpcServiceGrpc;
import ecommerce.grpc.cart.GetCartRequest;
import ecommerce.grpc.cart.GetCartResponse;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class CartGrpcServiceImp extends CartGrpcServiceGrpc.CartGrpcServiceImplBase {
    private final CartService cartService;

    @Override
    public void getCartItemSelected(GetCartRequest request, StreamObserver<GetCartResponse> responseObserver) {
        Long userId = request.getUserId();
        List<CartItemDTO> cartItemDTOList = cartService.getCartItemsSelected(userId);
        GetCartResponse.Builder getCartResponse = GetCartResponse.newBuilder();
        for(CartItemDTO cartItemDTO :cartItemDTOList ){
            getCartResponse.addItem(CartDTO.newBuilder()
                            .setVariantId(cartItemDTO.getVariantId())
                            .setQuantity(cartItemDTO.getQuantity())
                    .build());
        }
        responseObserver.onNext(getCartResponse.build());
        responseObserver.onCompleted();
        log.info("Lấy sản phẩm ở cart sang order thành công");
    }
}
