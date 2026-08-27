package ecommerce.authservice.dto;

import lombok.*;

import java.util.List;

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
    private List<String> rolesCodes;
    private List<AddressDTO> addresses;
}
