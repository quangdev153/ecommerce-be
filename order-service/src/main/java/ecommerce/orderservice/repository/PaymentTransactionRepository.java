package ecommerce.orderservice.repository;


import ecommerce.common.repository.BaseRepository;
import ecommerce.orderservice.entity.PaymentTransaction;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentTransactionRepository extends BaseRepository<PaymentTransaction,Long> {

}
