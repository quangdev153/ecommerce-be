package ecommerce.productservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="shops")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Shop extends BaseEntity {
    @Column(name="user_id")
    private Long ownerId;

    @Column(name="name")
    private String name;

    @Column(name="address")
    private String address;

    @Column(name="description")
    private String description;

    @Column(name="rating")
    private Long rating;

    @Column(name="logo")
    private String logo;

}
