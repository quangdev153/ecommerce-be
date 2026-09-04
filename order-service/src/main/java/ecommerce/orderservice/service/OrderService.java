package ecommerce.orderservice.service;


import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.BusinessException;
import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.grpc.cart.CartDTO;
import ecommerce.grpc.cart.CartGrpcServiceGrpc;
import ecommerce.grpc.cart.GetCartRequest;
import ecommerce.grpc.cart.GetCartResponse;
import ecommerce.grpc.product.*;
import ecommerce.grpc.user.*;
import ecommerce.orderservice.constraints.OrderStatus;
import ecommerce.orderservice.dto.NotificationEvent;
import ecommerce.orderservice.dto.OrderDTO;
import ecommerce.orderservice.entity.*;
import ecommerce.orderservice.repository.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final KafkaTemplate<String,Object> kafkaTemplate;


    @GrpcClient("product-service")
    private ProductGrpcServiceGrpc.ProductGrpcServiceBlockingStub productStub;

    @GrpcClient("auth-service")
    private UserGrpcServiceGrpc.UserGrpcServiceBlockingStub userStub;

    @GrpcClient("cart-service")
    private CartGrpcServiceGrpc.CartGrpcServiceBlockingStub cartStub;

    @Transactional
    public void checkout(Long userId, OrderDTO request){

        GetAddressByIdRequest addressRequest = GetAddressByIdRequest.newBuilder()
                .setAddressId(request.getAddressId())
                .build();
        AddressGrpcDTO addressGrpcDTO = userStub.getAddressById(addressRequest);

        GetCartRequest cartRequest = GetCartRequest.newBuilder().setUserId(userId).build();
        GetCartResponse cartResponse = cartStub.getCartItemSelected(cartRequest);

         List<Long> variantIds = cartResponse.getItemList().stream().map(CartDTO::getVariantId).collect(Collectors.toList());
         if(variantIds.isEmpty()){
             throw new BusinessException("Giỏ hàng đang trống hoặc chưa chọn sản phẩm thanh toán");
         }
         //product
         GetVariantsByIdsRequest productReq = GetVariantsByIdsRequest.newBuilder()
                        .addAllVariantIds(variantIds).build();
         GetVariantsByIdsResponse productRes = productStub.getVariantsByIds(productReq);

         Map<Long, VariantDTO> productMap = productRes.getVariantsList().stream()
                        .collect(Collectors.toMap(VariantDTO::getId, v -> v));

                Order order = new Order();
                order.setUserId(userId);
                order.setOrderName(addressGrpcDTO.getOwnerName());
                order.setOrderPhone(addressGrpcDTO.getPhone());
                order.setOrderFullAddress(addressGrpcDTO.getFullAddress());
                order.setPaymentMethod(request.getPaymentMethod());
                order.setOrderStatus(OrderStatus.PENDING);
                BigDecimal calculatedTotal = BigDecimal.ZERO;

                List<OrderItem> orderItems = new ArrayList<>();
                
                for (CartDTO cartItem : cartResponse.getItemList()) {
                    VariantDTO product = productMap.get(cartItem.getVariantId());

                    if (product == null) throw new RuntimeException("SP không tồn tại!");
                    if (product.getStock() < cartItem.getQuantity()) {
                        throw new RuntimeException("SP '" + product.getName() + "' hết hàng!");
                    }
                    BigDecimal priceAtPurchase = BigDecimal.valueOf(product.getPrice());
                    BigDecimal itemTotal = priceAtPurchase.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                    double finalItemTotal = itemTotal.doubleValue();

                    GetVoucherRequest requestVoucher = GetVoucherRequest.newBuilder()
                            .setCode(request.getVoucher())
                            .setShopId(product.getShopId())
                            .setOrderAmount(finalItemTotal)
                            .build();

                    GetVoucherResponse responseVoucher = productStub.discountVoucher(requestVoucher);
                    BigDecimal newTotal = BigDecimal.valueOf(finalItemTotal - responseVoucher.getDiscountAmount());

                    calculatedTotal = calculatedTotal.add(newTotal);

                OrderItem orderItem = new OrderItem();
                    orderItem.setVariantId(cartItem.getVariantId());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setUnitPrice(priceAtPurchase);
                    orderItems.add(orderItem);
                    order.setShopId(product.getShopId());

                GetQuantityVariantRequest request1 =  GetQuantityVariantRequest.newBuilder()
                        .setVariantId(cartItem.getVariantId())
                        .setQuantity(cartItem.getQuantity())
                        .build();
                GetQuantityVariantResponse response= productStub.deductQuantity(request1);
                log.info("Trừ số lượng tồn kho sản phẩm thành công");
                }

                order.setTotalPrice(calculatedTotal);

                Order savedOrder = orderRepository.save(order);
                for (OrderItem item : orderItems) {
                    item.setOrderId(savedOrder.getId());
                }
                orderItemRepository.saveAll(orderItems);
                log.info("Đặt hàng thành công! Mã đơn: " + savedOrder.getId());

                log.info("Sự kiện thông báo");
        NotificationEvent event = NotificationEvent.builder()
                .orderId(savedOrder.getId())
                .userId(savedOrder.getUserId())
                .message("Đơn hàng #" + savedOrder.getId() + "của bạn đã được đặt thành công. Shop đang chuẩn bị hàng!")
                .type("ORDER")
                .build();

        kafkaTemplate.send("order-notifications",event);
        log.info("Đã bắn sự kiện thành công với userId {}",userId);
    }



    @Transactional
    public PageDTO<OrderDTO> getOrderByUserId(Long userId,int page, int size){
        Pageable pageable = PageRequest.of(page-1, size);
        Page<Order> order = orderRepository.findByUserIdAndOrderStatus(userId, OrderStatus.DELIVERED,pageable);

        List<Long> orderIds = order.getContent().stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdIn(orderIds);

        List<Long> variantIds = orderItems.stream().map(OrderItem::getOrderId).collect(Collectors.toList());
        GetVariantsByIdsRequest request =  GetVariantsByIdsRequest.newBuilder().addAllVariantIds(variantIds).build();
        GetVariantsByIdsResponse response = productStub.getVariantsByIds(request);
        Map<Long,VariantDTO> productMap = response.getVariantsList().stream().collect(Collectors.toMap(VariantDTO::getId,variantDTO -> variantDTO));
        List<OrderDTO> result = new ArrayList<>();
        for (Order o : order ) {
            List<OrderItem> items = orderItems.stream().filter(orderItem -> orderItem.getOrderId().equals(o.getId())).toList();
            List<OrderDTO.OrderItemRequest> itemResponse = new ArrayList<>();
            for(OrderItem item :items){
                VariantDTO product = productMap.get(item.getVariantId());
                String name = product.getName().isEmpty() ? product.getName() : "Không xác định được sản phẩm";
                String image = product.getImage().isEmpty() ? product.getImage() : "Không xác định được ảnh của sản phẩm";

                OrderDTO.OrderItemRequest orderItemResponse = OrderDTO.OrderItemRequest.builder()
                        .priceAtPurchase(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .variantName(name)
                        .imageUrl(image)
                        .build();
                itemResponse.add(orderItemResponse);
            }
           OrderDTO orderDTOs = OrderDTO.builder()
                   .id(o.getId())
                   .fullShippingAddress(o.getOrderFullAddress())
                   .paymentMethod(o.getPaymentMethod())
                   .items(itemResponse)
                   .status(o.getOrderStatus())
                   .totalAmount(o.getTotalPrice())
                   .build();
            result.add(orderDTOs);

        }
        PageDTO<OrderDTO> pageDTO = new PageDTO<>();
        pageDTO.setData(result);
        pageDTO.setPage(order.getNumber());
        pageDTO.setTotal(order.getTotalPages());
        pageDTO.setHasMore(order.hasNext());
        return pageDTO;
    }


    @Transactional
    public OrderDTO getOrderDetails(Long userId, Long orderId){
        Order order = orderRepository.findByIdAndUserId(orderId,userId).orElseThrow(() -> new ResourceNotFoundException("Oder not found"));
        List<OrderItem> orderItem = orderItemRepository.findByOrderId(order.getId());
        List<Long> variantIds = orderItem.stream().map(OrderItem::getVariantId).toList();
        GetVariantsByIdsRequest request = GetVariantsByIdsRequest.newBuilder().addAllVariantIds(variantIds).build();
        GetVariantsByIdsResponse response = productStub.getVariantsByIds(request);

        Map<Long,VariantDTO> productMap = response.getVariantsList().stream().collect(Collectors.toMap(VariantDTO::getId,variantDTO -> variantDTO));

        List<OrderDTO.OrderItemRequest> itemResponse = new ArrayList<>();
        for (OrderItem item : orderItem) {
            VariantDTO product = productMap.get(item.getVariantId());
            String name = product.getName().isEmpty() ? product.getName() : "Không xác định được sản phẩm";
            String image = product.getImage().isEmpty() ? product.getImage() : "Không xác định được ảnh của sản phẩm";
            OrderDTO.OrderItemRequest orderItemResponse = OrderDTO.OrderItemRequest.builder()
                    .variantName(name)
                    .imageUrl(image)
                    .priceAtPurchase(item.getUnitPrice())
                    .build();
            itemResponse.add(orderItemResponse);
        }
        return OrderDTO.builder()
                .id(order.getId())
                .fullShippingAddress(order.getOrderFullAddress())
                .totalAmount(order.getTotalPrice())
                .paymentMethod(order.getPaymentMethod())
                .status(order.getOrderStatus())
                .items(itemResponse)
                .build();
    }


    @Transactional
    public void cancleOrder(Long userId, Long orderId){
        Order order = orderRepository.findByIdAndUserId(orderId,userId).orElseThrow(() -> new ResourceNotFoundException("order not found"));

        if(order.getOrderStatus() == OrderStatus.SHIPPING || order.getOrderStatus() == OrderStatus.DELIVERED || order.getOrderStatus() == OrderStatus.APPROVE ){
            throw new BusinessException("Order đang trên đường giao rồi");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    @Transactional
    public void completeOrder(Long userId, Long orderid){
        Order order = orderRepository.findByIdAndUserId(orderid,userId).orElseThrow(() -> new ResourceNotFoundException("order not found"));
        order.setOrderStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);
    }

    @Transactional
    public List<OrderDTO> getOrderPending(Long userId){
        List<Order> orders = orderRepository.findByUserIdAndOrderStatus(userId,OrderStatus.PENDING);
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdIn(orderIds);

        List<Long> variantIds = orderItems.stream().map(OrderItem::getOrderId).collect(Collectors.toList());
        GetVariantsByIdsRequest request =  GetVariantsByIdsRequest.newBuilder().addAllVariantIds(variantIds).build();
        GetVariantsByIdsResponse response = productStub.getVariantsByIds(request);
        Map<Long,VariantDTO> productMap = response.getVariantsList().stream().collect(Collectors.toMap(VariantDTO::getId,variantDTO -> variantDTO));
        List<OrderDTO> result = new ArrayList<>();
        for (Order o : orders ) {
            List<OrderItem> items = orderItems.stream().filter(orderItem -> orderItem.getOrderId().equals(o.getId())).toList();
            List<OrderDTO.OrderItemRequest> itemResponse = new ArrayList<>();
            for(OrderItem item :items){
                VariantDTO product = productMap.get(item.getVariantId());
                String name = product.getName().isEmpty() ? product.getName() : "Không xác định được sản phẩm";
                String image = product.getImage().isEmpty() ? product.getImage() : "Không xác định được ảnh của sản phẩm";

                OrderDTO.OrderItemRequest orderItemResponse = OrderDTO.OrderItemRequest.builder()
                        .priceAtPurchase(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .variantName(name)
                        .imageUrl(image)
                        .build();
                itemResponse.add(orderItemResponse);
            }
            OrderDTO orderDTOs = OrderDTO.builder()
                    .id(o.getId())
                    .fullShippingAddress(o.getOrderFullAddress())
                    .paymentMethod(o.getPaymentMethod())
                    .items(itemResponse)
                    .status(o.getOrderStatus())
                    .totalAmount(o.getTotalPrice())
                    .build();
            result.add(orderDTOs);

        }
        return result;
    }


    @Transactional
    public void approveOrder(Long orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("order not found"));
        if(order.getOrderStatus() != OrderStatus.PENDING){
            throw new BusinessException("Lỗi không trong hàng đợi, không xác nhận được");
        }
        order.setOrderStatus(OrderStatus.APPROVE);
        orderRepository.save(order);
    }

    @Transactional
    public void updateOrderStatus(Long id){
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("order not found"));
        if(order.getOrderStatus() == OrderStatus.APPROVE ){
            order.setOrderStatus(OrderStatus.SHIPPING);
            orderRepository.save(order);
        }
    }


}
