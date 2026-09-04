package ecommerce.orderservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.orderservice.entity.OrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends BaseRepository<OrderItem,Long> {
    List<OrderItem> findByOrderIdIn(List<Long> orderId);
    List<OrderItem> findByOrderId(Long orderId);
}
