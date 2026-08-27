package ecommerce.authservice.repository;

import ecommerce.authservice.entity.Address;
import ecommerce.common.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;


@Repository
public interface AddressRepository extends BaseRepository<Address,Long>{
    Page<Address> findByUserId(Long userId, Pageable pageable);
    Address findByIdAndUserId(Long id, Long userId);
    Address findByUserIdAndIsDefaultTrue(Long userId);
}
