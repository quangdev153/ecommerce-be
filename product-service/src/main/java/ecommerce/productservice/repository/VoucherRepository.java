package ecommerce.productservice.repository;

import ecommerce.common.repository.BaseRepository;
import ecommerce.productservice.entity.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends BaseRepository<Voucher,Long> {
    Optional<Voucher>findByShopIdAndCodeAndIsActiveTrue(Long shopId, String code);
    Page<Voucher> findByShopId (Long shopId, Pageable pageable);
    List<Voucher> findByShopId(Long shopId);
}
