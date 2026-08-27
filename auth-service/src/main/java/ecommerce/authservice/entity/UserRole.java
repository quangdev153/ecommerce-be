package ecommerce.authservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name="user_roles")
@Getter
@Setter
@Builder
public class UserRole extends BaseEntity {
    private Long userId;
    private Long roleId;
}
