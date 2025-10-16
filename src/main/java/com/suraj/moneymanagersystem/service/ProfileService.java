package com.suraj.moneymanagersystem.service;

import com.suraj.moneymanagersystem.dto.AuthDTO;
import com.suraj.moneymanagersystem.dto.ProfileDTO;
import com.suraj.moneymanagersystem.entity.ProfileEntity;
import com.suraj.moneymanagersystem.repository.ProfileRepository;
import com.suraj.moneymanagersystem.until.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Value("${money.manager.backend.url}")
        private String backend_url;

    public ProfileDTO registerProfile(ProfileDTO profileDTO) {

        if (profileRepository.findByEmail(profileDTO.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered: " + profileDTO.getEmail());
        }

        ProfileEntity newProfile = toEntity(profileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile.setIsActive(false); // Inactive until activated via email
        newProfile = profileRepository.save(newProfile);

        // ✅ Send activation email
        String activationLink = backend_url+"/api/v1.0/activate?token=" + newProfile.getActivationToken();
        String subject = "Activate your Money Manager account";
        String body = "Hi " + newProfile.getFullName() + ",\n\n"
                + "Please click the link below to activate your account:\n"
                + activationLink + "\n\n"
                + "Thank you for joining Money Manager!";

        emailService.sendEmail(newProfile.getEmail(), subject, body);

        return toDTO(newProfile);
    }

    /**
     * Activates an account using a valid activation token.
     */
    public boolean activateProfile(String token) {
        return profileRepository.findByActivationToken(token)
                .map(profile -> {
                    profile.setIsActive(true);
                    profile.setActivationToken(null); // Invalidate token
                    profileRepository.save(profile);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Checks whether a user's account is active.
     */
    public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }

    /**
     * Retrieves the currently authenticated user's profile entity.
     */
    public ProfileEntity getCurrentProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));
    }

    /**
     * Fetches a user's public profile details by email.
     */
    public ProfileDTO getPublicProfile(String email) {
        ProfileEntity profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));

        return toDTO(profile);
    }

    /**
     * Authenticates a user and generates a JWT token.
     */
    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword())
            );
            if (!isAccountActive(authDTO.getEmail())) {
                throw new RuntimeException("Account not activated. Please check your email.");
            }
            // ✅ Fix: Load UserDetails to generate token
            UserDetails userDetails = userDetailsService.loadUserByUsername(authDTO.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            ProfileDTO user = getPublicProfile(authDTO.getEmail());

            return Map.of(
                    "token", token,
                    "user", user
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password.");
        }
    }


    // ===================== Utility Converters ===================== //

    private ProfileEntity toEntity(ProfileDTO dto) {
        return ProfileEntity.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword())) // Hash password once
                .profileImageUrl(dto.getProfileImageUrl())
                .build();
    }

    private ProfileDTO toDTO(ProfileEntity entity) {
        return ProfileDTO.builder()
                .id(entity.getId())
                .fullName(entity.getFullName())
                .email(entity.getEmail())
                .profileImageUrl(entity.getProfileImageUrl())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
