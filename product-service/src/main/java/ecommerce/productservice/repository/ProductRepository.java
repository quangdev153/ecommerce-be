package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends BaseRepository<Product,Long>, JpaSpecificationExecutor<Product> {

    Page<Product> findByCategoryId(Long ids, Pageable pageable);

    List<Product> findTop5ByNameContainingIgnoreCase(String name);

   Page<Product> findByShopId(Long shopId,Pageable pageable);

   Optional<Product> findByIdAndShopId(Long id, Long shopId);
}
