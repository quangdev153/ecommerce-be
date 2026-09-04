package ecommerce.productservice.dto;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CategoryDTO {
    private String categoryName;

    private String categoryDescription;

    private Boolean isActive;

    private Boolean isDeleted;

    private Long parentId;
}
