package ecommerce.authservice.service;


import ecommerce.authservice.controller.AuthController;
import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.entity.PasswordReset;
import ecommerce.authservice.entity.User;
import ecommerce.authservice.dto.AuthDTO;
import ecommerce.authservice.entity.RefreshToken;
import ecommerce.authservice.repository.PasswordResetRepository;
import ecommerce.authservice.repository.RefreshTokenRepository;
import ecommerce.common.exception.BusinessException;
import ecommerce.common.security.JWTUtil;
import ecommerce.common.exception.ResourceNotFoundException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JWTUtil jwtUtil;
    private final ecommerce.authservice.repository.UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final JavaMailSender  javaMailSender;

    @Transactional
    public AuthDTO login(UserDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new ResourceNotFoundException("User-not-found"));

        String token = jwtUtil.generateToken(user.getId(),user.getEmail());

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return AuthDTO.builder()
                .access_token(token)
                .refresh_token(refreshToken.getRefreshToken())
                .build();
    }

    @Transactional
    public void register(UserDTO request) {
        if(userRepository.existsByEmail(request.getEmail())){
            throw new ResourceNotFoundException("User-exitst");
        }

        if(request.getPhone() != null && userRepository.existsByPhone(request.getPhone())){
            throw new ResourceNotFoundException("User-exitst");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAvatar(null);
        user.setGender("OTHER");
        user.setStatus("ACTIVE");
        user.setUsername(null);
        user.setFullname(request.getFullname());
        userRepository.save(user);
    }


    @Transactional
    public AuthDTO refreshToken(String refreshToken) {
        RefreshToken refreshToken1= refreshTokenRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new ResourceNotFoundException("RefreshToken-not-found"));
        refreshTokenService.verifyRefreshToken(refreshToken1);

        User user = userRepository.findById(refreshToken1.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User-not-found"));
        String newToken = jwtUtil.generateToken(user.getId(),user.getEmail());
        
        refreshTokenRepository.delete(refreshToken1);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);
        
        return AuthDTO.builder()
                .access_token(newToken)
                .refresh_token(newRefreshToken.getRefreshToken())
                .build();

    }

    @Transactional
    public void logout(String refreshToken) {
        RefreshToken refreshToken1= refreshTokenRepository.findByRefreshToken(refreshToken).orElseThrow(() -> new ResourceNotFoundException("RefreshToken-not-found"));
        refreshTokenRepository.delete(refreshToken1);
    }

    @Transactional
    public void forgotPassword(String email) {
    User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User-not-found"));
        passwordResetRepository.deleteByUserId(user.getId());

    String token = jwtUtil.generateToken(user.getId(),user.getEmail());
    PasswordReset passwordReset = PasswordReset.builder()
            .token(token)
            .userId(user.getId())
            .email(email)
            .expiryDate(LocalDateTime.now().plusMinutes(15))
            .build();
    passwordResetRepository.save(passwordReset);
        String url = "http://localhost:3000/reset-password?token=" + token;
        sendResetEmail(email, user.getFullname(), url);
    }


    @Transactional
    public void changePassword(AuthController.PasswordResetRequest request){
        PasswordReset passwordReset = passwordResetRepository.findByToken(request.getToken()).orElseThrow(() -> new ResourceNotFoundException("Token-not-found"));
        if(passwordReset.isExpired()){
            passwordResetRepository.delete(passwordReset);
            throw new ResourceNotFoundException("Token-expired");
        }
        User user = userRepository.findByEmail(passwordReset.getEmail()).orElseThrow(() -> new ResourceNotFoundException("User-not-found"));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        passwordResetRepository.save(passwordReset);
        log.info("Thay đổi mật khẩu thành công");
    }

    private void sendResetEmail(String email, String fullname, String url) {
        try{
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,true,"UTF-8");
            helper.setTo(email);
            helper.setSubject("[QShop] Bấm vào link bên dưới để đặt lại mật khẩu");
            helper.setFrom("minhquangdotcom@gmail.com","QShop");
            helper.setText(buildResetEmailHtml(fullname, url), true);
            javaMailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        } 
    }




    private String buildResetEmailHtml(String fullname, String resetLink) {
        return """
        <!DOCTYPE html>
        <html lang="vi">
        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width,initial-scale=1.0">
        </head>
        <body style="margin:0;padding:0;background-color:#ffffff;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;">

          <table width="100%%" cellpadding="0" cellspacing="0" style="max-width:600px;margin:0 auto;padding:32px 16px;">

            <!-- LOGO -->
            <tr>
              <td align="center" style="padding-bottom:28px;">
                <table cellpadding="0" cellspacing="0">
                  <tr>
                    <td style="background-color:#4c1d95;width:40px;height:40px;border-radius:10px;text-align:center;vertical-align:middle;">
                      <span style="color:#ffffff;font-size:20px;font-weight:800;line-height:40px;display:block;">S</span>
                    </td>
                    <td style="padding-left:10px;vertical-align:middle;">
                      <span style="font-size:24px;font-weight:700;color:#0f172a;letter-spacing:-0.5px;">
                        Q<span style="color:#4c1d95;">Shop</span>
                      </span>
                    </td>
                  </tr>
                </table>
              </td>
            </tr>

            <!-- GREETING -->
            <tr>
              <td align="center" style="padding-bottom:8px;">
                <p style="margin:0;font-size:15px;color:#334155;">
                  Xin chào <strong>%s</strong>,
                </p>
              </td>
            </tr>

            <!-- DESC -->
            <tr>
              <td align="center" style="padding-bottom:32px;">
                <p style="margin:0;font-size:14px;color:#64748b;text-align:center;line-height:1.8;max-width:440px;">
                  Chúng tôi nhận được yêu cầu thiết lập mật khẩu đăng nhập mới<br>
                  cho tài khoản QShop của bạn.<br>
                  Vui lòng bấm vào nút bên dưới để đặt lại mật khẩu:
                </p>
              </td>
            </tr>

            <!-- CTA BUTTON -->
            <tr>
              <td align="center" style="padding-bottom:32px;">
                <a href="%s"
                   style="display:inline-block;background-color:#4c1d95;color:#ffffff;font-size:16px;font-weight:700;text-decoration:none;padding:16px 48px;border-radius:12px;letter-spacing:0.2px;">
                  Đặt lại mật khẩu
                </a>
              </td>
            </tr>

            <!-- EXPIRE WARNING -->
            <tr>
              <td align="center" style="padding-bottom:32px;">
                <p style="margin:0;font-size:13px;color:#475569;text-align:center;line-height:1.7;">
                  Link có hiệu lực trong <strong>15 phút</strong>.
                  Lưu ý: <strong>KHÔNG chia sẻ link này với bất kỳ ai</strong>,<br>
                  kể cả nhân viên QShop.
                </p>
              </td>
            </tr>

            <!-- NOT YOU -->
            <tr>
              <td align="center" style="padding-bottom:12px;">
                <p style="margin:0;font-size:13px;color:#94a3b8;text-align:center;line-height:1.7;">
                  Nếu bạn không thực hiện yêu cầu này, vui lòng liên hệ
                  bộ phận hỗ trợ của QShop
                  <a href="mailto:support@QShop.com" style="color:#4c1d95;text-decoration:none;font-weight:600;">tại đây</a>.
                </p>
              </td>
            </tr>

            <!-- DIVIDER -->
            <tr>
              <td style="padding:24px 0;">
                <hr style="border:none;border-top:1px solid #e2e8f0;margin:0;">
              </td>
            </tr>

            <!-- SOCIAL -->
            <tr>
              <td align="center" style="padding-bottom:16px;">
                <table cellpadding="0" cellspacing="0">
                  <tr>
                    <td style="padding:0 8px;">
                      <a href="#" style="display:inline-block;width:36px;height:36px;background-color:#1e293b;border-radius:50%%;text-align:center;line-height:36px;text-decoration:none;">
                        <span style="color:#ffffff;font-size:14px;font-weight:700;">f</span>
                      </a>
                    </td>
                    <td style="padding:0 8px;">
                      <a href="#" style="display:inline-block;width:36px;height:36px;background-color:#1e293b;border-radius:50%%;text-align:center;line-height:36px;text-decoration:none;">
                        <span style="color:#ffffff;font-size:13px;font-weight:700;">in</span>
                      </a>
                    </td>
                    <td style="padding:0 8px;">
                      <a href="#" style="display:inline-block;width:36px;height:36px;background-color:#1e293b;border-radius:50%%;text-align:center;line-height:36px;text-decoration:none;">
                        <span style="color:#ffffff;font-size:11px;font-weight:700;">▶</span>
                      </a>
                    </td>
                  </tr>
                </table>
              </td>
            </tr>

            <!-- FOOTER TEXT -->
            <tr>
              <td align="center">
                <p style="margin:0 0 4px;font-size:12px;color:#94a3b8;">
                  Đây là email tự động. Vui lòng không trả lời email này.
                  Thêm <a href="mailto:no-reply@QShop.com" style="color:#4c1d95;text-decoration:none;">no-reply@QShop.com</a>
                  vào danh bạ để đảm bảo bạn luôn nhận được email từ chúng tôi.
                </p>
                <p style="margin:8px 0 0;font-size:12px;color:#cbd5e1;">
                  © 2025 QShop · Nền tảng thương mại điện tử · Hà Nội, Việt Nam
                </p>
              </td>
            </tr>

          </table>

        </body>
        </html>
        """
        .formatted(fullname, resetLink);
    }






}
