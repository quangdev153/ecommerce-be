package ecommerce.productservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDTO {
    private Long id;
    private String reviewContent;
    private Long rating;
    private List<String> images;
    private Boolean isDeleted;

    //product
    private Long productVariantId;
    private String productVariantName;


    private Long userId;
    private String userFullname;
    private String avatar;
}
