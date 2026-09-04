package ecommerce.productservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.util.List;

@Entity
@Table(name="reviews")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Review extends BaseEntity {

    private Long userId;
    private String comment;
    private Long rating;
    private Long orderItemId;
    private Long productVariantId;
    private List<String> images;
}

