package ecommerce.authservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="role_permissions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RolePermission extends BaseEntity {

    @Column(name="role_id")
    private Long roleId;

    @Column(name="permission_id")
    private Long permissionId;

}
