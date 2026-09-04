package ecommerce.cartservice.controller;

import ecommerce.cartservice.dto.CartItemDTO;
import ecommerce.cartservice.service.CartService;
import ecommerce.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<List<CartItemDTO>> getCartItem(@RequestHeader(name = "X-User-Id") Long userId) {
        return ApiResponse.success(cartService.getCartItems(userId), "get-cart-success");
    }

    @PostMapping("/items")
    public ApiResponse<Void> addCartItem(@RequestHeader(name = "X-User-Id") Long userId,
                                         @RequestParam Long variantId,
                                         @RequestParam Integer quantity
                                         ){
        cartService.addToCart(userId, variantId, quantity);
        return ApiResponse.success(null,"add-cart-success");
    }


    @DeleteMapping("/delete/items/{id}")
    public ApiResponse<Void> deleteItem(@RequestHeader(name = "X-User-Id") Long userId,
                                        @PathVariable(name = "id") Long variantId){
        cartService.removeItemFromCart(userId, variantId);
        return ApiResponse.success(null,"delete-cart-success");
    }

    @DeleteMapping
    public ApiResponse<Void> deleteAll(@RequestHeader(name = "X-User-Id") Long userId){
        cartService.removeAllFromCart(userId);
        return ApiResponse.success(null,"delete-cart-success");
    }

    @PutMapping("/items/{id}")
    public ApiResponse<Void> updateQuantity(@RequestHeader(name = "X-User-Id") Long userId,
                                            @PathVariable(name = "id") Long variantId,
                                            @RequestParam Integer quantity) {
        cartService.updateCartItemQuantity(userId, variantId, quantity);
        return ApiResponse.success(null, "update-quantity-success");
    }

    @PutMapping("/items/{id}/select")
    public ApiResponse<Void> selectItem(@RequestHeader(name = "X-User-Id") Long userId,
                                        @PathVariable(name = "id") Long variantId,
                                        @RequestParam Boolean selected) {
        cartService.selectCartItem(userId, variantId, selected);
        return ApiResponse.success(null, "select-item-success");
    }

}
