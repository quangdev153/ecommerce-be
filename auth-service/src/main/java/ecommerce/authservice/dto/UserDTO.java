package ecommerce.authservice.dto;

import lombok.*;

@Builder
@AllArgsConstructor
@Getter
@NoArgsConstructor
@Setter
public class UserDTO {
    private String fullname;
    private String username;
    private String email;
    private String password;
    private String phone;
    private String gender;
    private String avatar;
}
