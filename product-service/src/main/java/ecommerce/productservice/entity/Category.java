package ecommerce.productservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="categories")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Category extends BaseEntity {

    @Column(name="name",unique = true)
    private String categoryName;

    @Column(name="description")
    private String categoryDescription;

    @Column(name="is_active")
    private Boolean isActive;

    @Column(name="parent_id")
    private Long parentId;


}
