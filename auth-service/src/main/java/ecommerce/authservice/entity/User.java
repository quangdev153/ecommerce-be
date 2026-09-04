package ecommerce.authservice.entity;


import ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="users")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class User extends BaseEntity {
    @Column(name="fullname")
    private String fullname;

    @Column(name = "username")
    private String username;

    @Column(name="email")
    private String email;

    @Column(name="password")
    private String password;

    @Column(name="phone")
    private String phone;

    @Column(name="status")
    private String status;

    @Column(name="avatar")
    private String avatar;

    @Column(name="gender")
    private String gender;


}
