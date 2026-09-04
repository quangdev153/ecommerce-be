package ecommerce.productservice.service;


import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.BusinessException;
import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.productservice.dto.ShopDTO;
import ecommerce.productservice.dto.VoucherDTO;
import ecommerce.productservice.entity.Shop;
import ecommerce.productservice.entity.Voucher;
import ecommerce.productservice.repository.ShopRepository;
import ecommerce.productservice.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopService {
    private final ShopRepository shopRepository;
    private final VoucherRepository voucherRepository;

    @Transactional
    public ShopDTO getShop(Long id){
        Shop shop = shopRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("shop-not-found"));
        return mapToResponse(shop);
    }

    @Transactional
    public PageDTO<VoucherDTO> getVouchers(Long shopId,int page, int size){
        Pageable pageable = PageRequest.of(page-1,size);
        Page<Voucher> vouchers = voucherRepository.findByShopId(shopId,pageable);
        List<VoucherDTO> voucherDTOS = vouchers.getContent().stream().map(this::mapToResponseVoucher).toList();
        PageDTO<VoucherDTO> pageDTO = new PageDTO<>();
        pageDTO.setData(voucherDTOS);
        pageDTO.setPage(vouchers.getNumber());
        pageDTO.setTotal(vouchers.getTotalPages());
        pageDTO.setHasMore(vouchers.hasNext());
        return pageDTO;
    }

    @Transactional
    public VoucherDTO addVoucher(Long userId, VoucherDTO request){
        Shop shop = shopRepository.findByOwnerId(userId).orElseThrow(() -> new BusinessException("Shop không tồn tại để add voucher"));
        List<Voucher> voucherList = voucherRepository.findByShopId(shop.getId());
        boolean isExist = voucherList.stream().anyMatch(voucher -> voucher.getCode().equalsIgnoreCase(request.getCode()));
        if(isExist){
            throw new BusinessException("Code này đã tồn tại rồi, vui lòng kích hoạt lại(Nếu muốn)");
        }
        Voucher voucher = Voucher.builder()
                .shopId(shop.getId())
                .code(request.getCode())
                .usageLimit(request.getUsageLimit())
                .type(request.getType())
                .isActive(true)
                .minOrderAmount(request.getMinOrderAmount())
                .discountValue(request.getDiscountValue())
                .build();
        voucherRepository.save(voucher);
        return mapToResponseVoucher(voucher);
    }



    private VoucherDTO mapToResponseVoucher(Voucher voucher){
        return VoucherDTO.builder()
                .isActive(voucher.getIsActive())
                .type(voucher.getType())
                .code(voucher.getCode())
                .discountValue(voucher.getDiscountValue())
                .minOrderAmount(voucher.getMinOrderAmount())
                .usageLimit(voucher.getUsageLimit())
                .build();
    }


    private ShopDTO mapToResponse(Shop shop){
        return ShopDTO.builder()
                .name(shop.getName())
                .description(shop.getDescription())
                .address(shop.getAddress())
                .rating(shop.getRating())
                .isDeleted(shop.getIsDeleted())
                .logo(shop.getLogo())
                .build();
    }



}
