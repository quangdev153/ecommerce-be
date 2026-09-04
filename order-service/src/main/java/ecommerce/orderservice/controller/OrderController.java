package ecommerce.orderservice.controller;

import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.orderservice.dto.OrderDTO;
import ecommerce.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.shaded.com.google.protobuf.Api;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/ordersCheckout")
    public ApiResponse<Void> checkout(@RequestHeader(name = "X-User-Id") Long userId,
                                          @RequestBody OrderDTO request) {
        orderService.checkout(userId,request);
        return ApiResponse.success(null,"checkout-success");
    }

    @GetMapping("/me")
    public ApiResponse<PageDTO<OrderDTO>> getOrderByUserId(@RequestHeader(name = "X-User-Id") Long userId,
                                                           @RequestParam(defaultValue = "1") Integer page,
                                                           @RequestParam(defaultValue = "10")  Integer size) {
        return ApiResponse.success(orderService.getOrderByUserId(userId,page,size),"get order by user success");
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDTO> getOrderDetails(@RequestHeader(name = "X-User-Id") Long userId,
                                                 @PathVariable(name="id") Long orderId){
        return ApiResponse.success(orderService.getOrderDetails(userId,orderId),"get-order-detail-success");

    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancleOrder(@RequestHeader(name="X-User-Id") Long userId,
                                         @PathVariable(name="id") Long orderId){
        orderService.cancleOrder(userId,orderId);
        return ApiResponse.success(null,"cancle-order-success");
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<Void> completeOrder(@RequestHeader(name="X-User-Id") Long userId,
                                           @PathVariable Long id){
        orderService.completeOrder(userId,id);
        return ApiResponse.success(null,"complete-order-success");
    }

    @GetMapping("/shop-orders")
    public ApiResponse<List<OrderDTO>> getOrderPending(@RequestHeader(name = "X-User-Id")Long userId){
        return ApiResponse.success(orderService.getOrderPending(userId),"get-order-pending-success");
    }

    @PutMapping("/shop-orders/{id}/approve")
    public ApiResponse<Void> approveOrder(@PathVariable Long id){
        orderService.approveOrder(id);
        return ApiResponse.success(null,"approve-order-success");
    }

    @PatchMapping("/shop-orders/{id}/status")
    public ApiResponse<Void> updateOrderStatus(@PathVariable Long id){
        orderService.updateOrderStatus(id);
        return ApiResponse.success(null,"update-order-status-success");
    }

}
