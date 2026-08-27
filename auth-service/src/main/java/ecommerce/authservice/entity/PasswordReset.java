package ecommerce.authservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class PasswordReset extends BaseEntity {

    private String token;
    private Long userId;
    private String email;
    private LocalDateTime expiryDate;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiryDate);
    }

}
