package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends BaseRepository<Category,Long> {

    Page<Category> findAllByIsDeletedFalse(Pageable pageable);

}
