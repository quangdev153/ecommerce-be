package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.ProductVariants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends BaseRepository<ProductVariants,Long> {
    Page<ProductVariants> findByProductIdIn(List<Long>  productIds, Pageable pageable);
    List<ProductVariants> findByProductIdIn(List<Long> productIds);
    List<ProductVariants> findByProductId(Long productId);
    List<ProductVariants> findByIdIn(List<Long> productId);
}
