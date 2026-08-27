package ecommerce.authservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name="payment_methods")
@AllArgsConstructor
@NoArgsConstructor
public class PaymentMethod extends BaseEntity {
    private Long userId;
    private String provider; //vd: VNPAY, MOMO
    private String accountNumber;

}
