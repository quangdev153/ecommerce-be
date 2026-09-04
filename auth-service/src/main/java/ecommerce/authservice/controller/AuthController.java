package ecommerce.authservice.controller;


import ecommerce.authservice.dto.AddressDTO;
import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.dto.AuthDTO;
import ecommerce.authservice.service.AuthService;
import ecommerce.authservice.service.UserService;
import ecommerce.authservice.util.CookieUtil;
import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.BusinessException;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDTO>> login (@RequestBody UserDTO request){
        AuthDTO data = authService.login(request);
        ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",data.getAccess_token(),60L*5);
        ResponseCookie refresToken = CookieUtil.responseCookie("Qshop_refresh_token",data.getRefresh_token(),60L*60*24*30);
        data.setAccess_token(null);
        data.setRefresh_token(null);
         ApiResponse<AuthDTO> response =ApiResponse.success(data,"login-success");
         return ResponseEntity.ok()
                 .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                 .header(HttpHeaders.SET_COOKIE,refresToken.toString())
                 .body(response);

    }

    @PostMapping("/register")
    public ApiResponse<Void>register (@RequestBody UserDTO request ){
        authService.register(request);
        return ApiResponse.success(null,"register-success");
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>>logout(@CookieValue(name="Qshop_refresh_token") String refreshtoken){
        if(refreshtoken!=null){
            authService.logout(refreshtoken);
        }
        ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",null,0L);
        ResponseCookie responseCookie = CookieUtil.responseCookie("Qshop_refresh_token",null,0L);

        ApiResponse<Void> response= ApiResponse.success(null,"logout-success");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                .header(HttpHeaders.SET_COOKIE,responseCookie.toString())
                .body(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthDTO>>refreshToken(@CookieValue("Qshop_refresh_token") String refreshtoken){
        if(refreshtoken!=null){
            AuthDTO data=authService.refreshToken(refreshtoken);
            ResponseCookie accessToken = CookieUtil.responseCookie("Qshop_token",data.getAccess_token(),60L*5);
            ResponseCookie refreshToken = CookieUtil.responseCookie("Qshop_refresh_token",data.getRefresh_token(),60L*60*24*30);
            data.setAccess_token(null);
            data.setRefresh_token(null);
            ApiResponse<AuthDTO> response= ApiResponse.success(data,"refresh-token-success");
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE,accessToken.toString())
                    .header(HttpHeaders.SET_COOKIE,refreshToken.toString())
                    .body(response);
        }
        throw new BusinessException("refresh-token-invalid");
    }

    @GetMapping("/me")
    public ApiResponse<UserDTO> getUser(@RequestHeader(name = "X-User-Id") Long userId) {
        return ApiResponse.success(userService.getUser(userId),"get-user-success");

    }

    @GetMapping("/me/addresses")
    public ApiResponse<PageDTO<AddressDTO>> getAllAddresses(@RequestHeader(name = "X-User-Id") Long userId,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "10") int size
                                                            ) {

        return ApiResponse.success(userService.getAllAddressByUser(userId,page,size),"get-all-address-sucess");
    }

    @PostMapping("/me/addresses")
    public ApiResponse<AddressDTO> createAddress(@RequestHeader(name = "X-User-Id") Long userId,@RequestBody AddressDTO addressDTO){
        return ApiResponse.success(userService.createAddress(userId,addressDTO),"create-address-success");
    }

    @PutMapping("/me/addresses/{id} ")
    public ApiResponse<AddressDTO> updateAddress(@RequestHeader(name = "X-User-Id") Long userId,@PathVariable Long id,@RequestBody AddressDTO addressDTO){
        return ApiResponse.success(userService.updateAddress(userId,id, addressDTO),"update-address-success");
    }

    @DeleteMapping("/me/addresses/{id}")
    public ApiResponse<Void> deleteAddress(@RequestHeader(name = "X-User-Id") Long userId,@PathVariable Long id){
        userService.deleteAddress(userId,id);
        return ApiResponse.success(null,"delete-address-success");
    }

    @PutMapping("/me/addresses/{id}/default")
    public ApiResponse<Void> defaultAddress(@PathVariable Long id, @RequestHeader(name = "X-User-Id") Long userId){
        userService.defaultAddress(id,userId);
        return ApiResponse.success(null,"default-address-success");
    }

    @PostMapping("/forgot")
    public ApiResponse<Void> forgotPassword(@RequestBody Map<String,String> request){
        String email = request.get("email");
        if(email==null || email.isEmpty()){
            throw new BusinessException("email-invalid");
        }
        authService.forgotPassword(email);
        return ApiResponse.success(null,"forgot-password-success");
    }

    @Data
    public static class PasswordResetRequest{
        private String token;
        private String newPassword;
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@RequestBody PasswordResetRequest request){
        if(request.getToken()==null || request.getNewPassword()==null || request.getNewPassword().isEmpty() || request.getToken().isEmpty()){
            throw new BusinessException("token-invalid or password-null");
        }
        authService.changePassword(request);
        return ApiResponse.success(null,"change-password-success");
    }

    @PutMapping("/me")
    public ApiResponse<Void> updateUser(@RequestHeader(name = "X-User-Id") Long userId,@RequestBody UserDTO request){
        if(userId == null){
            throw new BusinessException("userId-invalid");
        }
        userService.updateUser(userId,request);
        return ApiResponse.success(null,"update-user-success");
    }

    @PutMapping("/me/avatar")
    public ApiResponse<Void> updateAva(@RequestHeader(name="X-User-Id") Long userId, @RequestBody String url){
        if(userId == null){
            throw new BusinessException("userId-invalid");
        }
        userService.updateAva(userId,url);
        return ApiResponse.success(null,"update-avatar-success");
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> updatePass(@RequestHeader(name = "X-User-Id") Long userId,Map<String,String> request){
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        if(oldPassword==null || newPassword==null || oldPassword.isEmpty() || newPassword.isEmpty()){
            throw new BusinessException("old-password-invalid");
        }
        userService.updatePass(userId,oldPassword,newPassword);
        return ApiResponse.success(null,"update-pass-success");
    }


}
