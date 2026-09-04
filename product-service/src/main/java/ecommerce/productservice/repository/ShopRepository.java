package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.Shop;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShopRepository extends BaseRepository<Shop,Long> {
    Optional<Shop> findByOwnerId(Long userId);

}
