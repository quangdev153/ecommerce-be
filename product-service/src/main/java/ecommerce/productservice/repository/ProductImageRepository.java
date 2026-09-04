package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.ProductImage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends BaseRepository<ProductImage,Long> {
    List<ProductImage> findByProductIdIn(List<Long> productId);

    List<ProductImage> findByProductId(Long productId);
}
