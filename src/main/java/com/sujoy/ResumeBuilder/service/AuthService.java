package com.sujoy.ResumeBuilder.service;

import com.sujoy.ResumeBuilder.Document.User;
import com.sujoy.ResumeBuilder.dto.AuthResponse;
import com.sujoy.ResumeBuilder.dto.RegisterRequest;
import com.sujoy.ResumeBuilder.exception.ResourceExistException;
import com.sujoy.ResumeBuilder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final EmailService emailService;

@Value("${app.base.url:http://localhost:8080}")
    private String appBaseUrl;

    public AuthResponse register(RegisterRequest request) {
        log.info("Inside AuthService: register() {}", request);
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceExistException("User already Exists with this Email");
        }
        User newUser = toDocument(request);

        userRepository.save(newUser);

        sendVerificationEmail(newUser);

        return toResponse(newUser);

    }

    private void sendVerificationEmail(User newUser) {
        log.info("Inside sendVerificationEmail(): {}", newUser);
        try {
            String link = appBaseUrl + "/api/auth/verify-email?token=" + newUser.getVerificationToken();
            String html = "<div style='font-family:sans-serif'>"+
                        "<h2> Verify your Email </h2>"+
                        "<p> Hi " + newUser.getName() + ", please confirm your Email to activate your Account. </p>"+
                        "<p> <a href='" + link +
                        "' style= 'display:inline-block; padding:10px 16px; background:#6366f1; color:#fff; border-radius:6px; text-decoration:none'> Verify Email</a> </p>"+
                        "<p> Or copy this Link: " + link + "</p>"+
                        "<p> This link expires in 24 hours.</p>"+
                        "</div>";
            emailService.sentHtmlEmail(newUser.getEmail(),"Verify yor email", html);
        }catch (Exception e){
            log.error("Exception occur at sendVerificationEmail(): {}", e.getMessage());
            throw new RuntimeException("Failed to send verification Email: " + e.getMessage());
        }
    }

    private AuthResponse toResponse(User newUser) {
        return AuthResponse.builder()
                .id(newUser.getId())
                .name(newUser.getName())
                .email(newUser.getEmail())
                .profileImageUrl(newUser.getProfileImageUrl())
                .emailVerified(newUser.isEmailVerified())
                .subscriptionPlan(newUser.getSubscriptionPlan())
                .createdAt(newUser.getCreatedAt())
                .updatedAt(newUser.getUpdatedAt())
                .build();
    }

    private User toDocument(RegisterRequest request) {
        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .profileImageUrl(request.getProfileImageUrl())
                .subscriptionPlan("Basic")
                .emailVerified(false)
                .verificationToken(UUID.randomUUID().toString())
                .verificationExpires(LocalDateTime.now().plusHours(24))
                .build();
    }

    public void verifyEmail(String token){
        log.info("Inside AuthService: verifyEmail(): {}", token);
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or Expired verification token"));

        if (user.getVerificationExpires() != null && user.getVerificationExpires().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Verification token expired. Please request new token ");
        }

        user.setEmailVerified(true);
        user.setVerificationExpires(null);
        user.setVerificationToken(null);
        userRepository.save(user);
    }
}
