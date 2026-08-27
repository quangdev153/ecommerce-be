package ecommerce.authservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="addresses")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Address extends BaseEntity {

    @Column(name="owner")
    private String ownerName;

    @Column(name = "phone")
    private String phone;

    @Column(name="address_name")
    private String addressName; // so nha, ten duong

    @Column(name="is_default")
    private Boolean isDefault;

    @Column(name="type")
    private String type; // Văn phòng, Nhà riêng

    @Column(name="ward")
    private String ward; // phuong xa

    @Column(name="city")
    private String city;

    private Long userId;


}
