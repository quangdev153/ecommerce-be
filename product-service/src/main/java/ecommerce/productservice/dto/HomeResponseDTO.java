package ecommerce.productservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HomeResponseDTO {
    private List<BannerDTO> banners;
    private List<FlashSaleDTO> flashSales;
    private List<ProductDTO> topSeller;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BannerDTO {
        private String imageUrl;
        private String linkTo; //baamsms vào ảnh ra chi tiết sản phẩm
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FlashSaleDTO {
        private Long variantId;
        private String name;
        private Double flashSalePrice;
        private Double originalPrice;
        private Integer stock;
    }


}
