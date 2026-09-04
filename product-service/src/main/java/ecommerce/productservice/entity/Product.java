package ecommerce.productservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Product extends BaseEntity {

    private String name;

    private String description;

    private Long shopId;

    private Boolean active;

    private String slug;

    private Double avgRating;

//    private String status;

    private Long categoryId;

    private Integer soldCount = 0; // số lượng sản phẩm này được bán

}
