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
@Table(name="permissions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Permission extends BaseEntity {

    @Column(name="code",nullable = false)
    private String  code;

    @Column(name="action")
    private String action;

    @Column(name="description")
    private String description;

}
