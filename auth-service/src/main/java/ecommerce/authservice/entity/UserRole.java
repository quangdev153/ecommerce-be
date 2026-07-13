package ecommerce.authservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name="user_roles")
@Getter
@Setter
public class UserRole extends BaseEntity {
    private Long userId;
    private Long roleId;
}
