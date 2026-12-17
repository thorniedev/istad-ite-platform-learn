package kh.edu.istad.platform.iam.infrastructure.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.auth.TwoFactorOtpUseCase;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class TwoFactorAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    public static final String PENDING_2FA_USERNAME = "PENDING_2FA_USERNAME";
    public static final String PENDING_2FA_EMAIL = "PENDING_2FA_EMAIL";

    private final UserRepositoryPort userRepository;
    private final TwoFactorOtpUseCase twoFactorOtpUseCase;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws ServletException, IOException {

        User user = userRepository.findByUsername(authentication.getName()).orElse(null);

        if (user != null && user.isTwoFactorEnabled()) {
            // 1. Revoke full SecurityContext until 2FA OTP is verified
            SecurityContextHolder.clearContext();
            securityContextRepository.saveContext(SecurityContextHolder.createEmptyContext(), request, response);

            // 2. Keep pending 2FA identity in Redis HttpSession (SPRING_SECURITY_SAVED_REQUEST stays intact)
            HttpSession session = request.getSession(true);
            session.setAttribute(PENDING_2FA_USERNAME, user.getUsername());
            session.setAttribute(PENDING_2FA_EMAIL, user.getEmail());

            // 3. Send 6-digit OTP to user email
            twoFactorOtpUseCase.sendOtp(user.getUsername(), user.getEmail());

            getRedirectStrategy().sendRedirect(request, response, "/verify-2fa");
            return;
        }

        super.onAuthenticationSuccess(request, response, authentication);
    }
}