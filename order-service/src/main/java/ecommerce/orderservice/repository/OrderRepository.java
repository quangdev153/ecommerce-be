package ecommerce.orderservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.orderservice.constraints.OrderStatus;
import ecommerce.orderservice.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends BaseRepository<Order,Long> {

    Page<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus, Pageable pageable);
    List<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus);
    Optional<Order> findByIdAndUserId(Long orderId, Long userId);

}
