package ecommerce.authservice.dto;


import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AuthDTO {
    private String access_token;
    private String refresh_token;
}
