package ecommerce.productservice.controller;

import com.google.protobuf.Api;
import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.productservice.dto.ProductDTO;
import ecommerce.productservice.dto.ShopDTO;
import ecommerce.productservice.dto.VoucherDTO;
import ecommerce.productservice.service.ProductService;
import ecommerce.productservice.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shops")
public class ShopController {

    private final ShopService shopService;
    private final ProductService productService;

    @GetMapping("/{id}")
    public ApiResponse<ShopDTO> getShop(@PathVariable Long id){
        return ApiResponse.success(shopService.getShop(id),"get-shop-success");
    }

    @GetMapping("/{id}/vouchers")
    public ApiResponse<PageDTO<VoucherDTO>> getVouchers(@PathVariable Long id,
                                                        @RequestParam(defaultValue = "1")int page,
                                                        @RequestParam(defaultValue = "10")int size){
        return ApiResponse.success(shopService.getVouchers(id,page,size),"get-voucher-success");
    }

    @PostMapping("/my-vouchers")
    public ApiResponse<VoucherDTO> addVouchers(@RequestHeader(name = "X-User-Id") long userId,
            @RequestBody VoucherDTO request){
        return ApiResponse.success(shopService.addVoucher(userId,request),"add-voucher-success");
    }

    @GetMapping("/my-products")
    public ApiResponse<PageDTO<ProductDTO>> getProducts(@RequestHeader(name = "X-User-Id")Long userId,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size){
        return ApiResponse.success(productService.getProducts(userId,page,size),"get-product-by-shop-success");
    }

    @PostMapping("/my-products")
    public ApiResponse<Void> addProduct(@RequestHeader(name = "X-User-Id") Long userId,@RequestBody ProductDTO request){
        productService.addProduct(userId,request);
        return ApiResponse.success(null,"add-product-success");
    }

    @PutMapping("/my-products/{id}/stock")
    public ApiResponse<Void> updateStock( @PathVariable(name = "id") Long variantId,
                                         @RequestParam Integer stock){
        productService.updateStock(variantId,stock);
        return ApiResponse.success(null,"update-stock-success");
    }

    @PutMapping("/my-products/{id}")
    public ApiResponse<Void> updateProduct(@PathVariable(name = "id") Long id,@RequestBody ProductDTO request){
        productService.updateProduct(id,request);
        return ApiResponse.success(null,"update-product-success");
    }

    @DeleteMapping("/my-products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable(name = "id") Long id){
        productService.deleteProduct(id);
        return ApiResponse.success(null,"delete-product-success");
    }
}
