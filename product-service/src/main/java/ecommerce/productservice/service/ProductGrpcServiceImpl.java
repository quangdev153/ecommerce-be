package ecommerce.productservice.service;

import ecommerce.common.exception.BusinessException;
import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.grpc.product.*;
import ecommerce.productservice.constant.VoucherType;
import ecommerce.productservice.entity.Product;
import ecommerce.productservice.entity.ProductVariants;
import ecommerce.productservice.entity.Shop;
import ecommerce.productservice.entity.Voucher;
import ecommerce.productservice.repository.ProductRepository;
import ecommerce.productservice.repository.ProductVariantRepository;
import ecommerce.productservice.repository.ShopRepository;
import ecommerce.productservice.repository.VoucherRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.stream.Collectors;


@GrpcService
@RequiredArgsConstructor
@Slf4j
public class ProductGrpcServiceImpl extends ProductGrpcServiceGrpc.ProductGrpcServiceImplBase {

    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final VoucherRepository voucherRepository;

    @Override
    public void getVariantByIds(GetProductVariantRequest request, StreamObserver<GetProductVariantResponse> responseStreamObserver){
        List<Long> variantsIds = request.getIdsList();
        List<ProductVariants> productVariants = productVariantRepository.findByIdIn(variantsIds);
        List<ProductVariantDTO> productVariantDTOS = productVariants.stream().map(p -> ProductVariantDTO.newBuilder()
                .setId(p.getId())
                .setImgUrl(p.getImage())
                .setName(p.getVariantName())
                .setPrice(p.getPrice().doubleValue())
                .setStock(p.getStock())
                .build()
        ).collect(Collectors.toList());

      GetProductVariantResponse response = GetProductVariantResponse.newBuilder()
              .addAllVariants(productVariantDTOS)
              .build();
      responseStreamObserver.onNext(response);
      responseStreamObserver.onCompleted();
    }

    @Override
    public void getVariantsByIds(GetVariantsByIdsRequest request, StreamObserver<GetVariantsByIdsResponse> response){
        List<Long> variantIds= request.getVariantIdsList();

        List<ProductVariants> variants = productVariantRepository.findByIdIn(variantIds);

        List<VariantDTO> grpcVariants = variants.stream().map(v -> {
                    Product products = productRepository.findById(v.getProductId()).orElseThrow(() -> new ResourceNotFoundException("product-not-found"));
                    Shop shop = shopRepository.findById(products.getShopId()).orElseThrow(() -> new ResourceNotFoundException("shop-not-found"));
                    return VariantDTO.newBuilder()
                            .setId(v.getId())
                            .setName(v.getVariantName())
                            .setPrice(v.getPrice().doubleValue())
                            .setImage(v.getImage())
                            .setStock(v.getStock())
                            .setShopId(shop.getId())
                            .build();
                }
        ).collect(Collectors.toList());

        GetVariantsByIdsResponse responseGrpc = GetVariantsByIdsResponse.newBuilder()
                .addAllVariants(grpcVariants)
                .build();

        response.onNext(responseGrpc);
        response.onCompleted();
    }

    @Override
    public void deductQuantity(GetQuantityVariantRequest request, StreamObserver<GetQuantityVariantResponse> responseObserver) {
        Long variantId = request.getVariantId();
        Integer quantity = request.getQuantity();
        ProductVariants productVariants = productVariantRepository.findById(variantId).orElseThrow(() -> new ResourceNotFoundException("product-not-found"));
        int newStock = productVariants.getStock()-quantity;
        if(newStock<0 ){
            log.error("Lỗi âm sản phẩm rồi");
        }
        productVariants.setStock(newStock);
        productVariantRepository.save(productVariants);
    }

    @Override
    public void discountVoucher(GetVoucherRequest request, StreamObserver<GetVoucherResponse> responseObserver) {
        Long shopId = request.getShopId();
        String code =  request.getCode();
        double orderAmount = request.getOrderAmount();
        Boolean isValid;
        Voucher voucher = voucherRepository.findByShopIdAndCodeAndIsActiveTrue(shopId,code).orElseThrow(()-> new ResourceNotFoundException("voucher-not-found"));
        isValid=true;
        Double discount = voucher.getDiscountValue();
        if(orderAmount < voucher.getMinOrderAmount() && voucher.getUsageLimit()==0){
            throw new BusinessException("Đơn không đủ tiền tối thiểu để dùng voucher này hoặc số lượng đã hết");
        }
        if(voucher.getType().equals(VoucherType.FIXED_AMOUNT)){
            discount = voucher.getDiscountValue();
        }
        else {
            discount = (orderAmount*discount)/100;
        }
        voucher.setUsageLimit(voucher.getUsageLimit()-1);
        voucherRepository.save(voucher);
        GetVoucherResponse response = GetVoucherResponse.newBuilder()
                .setDiscountAmount(discount)
                .setMessage("Lay giam gia thanh cong")
                .setValid(isValid).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
