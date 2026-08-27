package ecommerce.authservice.entity;

import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name="refresh_token")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RefreshToken extends BaseEntity {
    private String refreshToken;
    private Long userId;
    private Instant expiresDate;
}
