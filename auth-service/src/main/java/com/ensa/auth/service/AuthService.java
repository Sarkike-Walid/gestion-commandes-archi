package com.ensa.auth.service;

import com.ensa.auth.dto.AuthResponse;
import com.ensa.auth.dto.LoginRequest;
import com.ensa.auth.dto.RegisterRequest;
import com.ensa.auth.entity.Role;
import com.ensa.auth.entity.Utilisateur;
import com.ensa.auth.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Couche métier pour l'inscription et la connexion des utilisateurs.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Inscrit un nouvel utilisateur avec mot de passe hashé BCrypt et retourne un JWT.
     */
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Ce nom d'utilisateur est déjà utilisé : " + request.getUsername());
        }

        Role role = (request.getRole() != null) ? request.getRole() : Role.GESTIONNAIRE;

        Utilisateur utilisateur = Utilisateur.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        utilisateurRepository.save(utilisateur);
        String token = jwtService.generateToken(utilisateur);

        return AuthResponse.builder()
                .token(token)
                .username(utilisateur.getUsername())
                .role(utilisateur.getRole())
                .build();
    }

    /**
     * Vérifie les identifiants et retourne un JWT valide.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));

        if (!passwordEncoder.matches(request.getPassword(), utilisateur.getPassword())) {
            throw new BadCredentialsException("Identifiants invalides");
        }

        String token = jwtService.generateToken(utilisateur);
        return AuthResponse.builder()
                .token(token)
                .username(utilisateur.getUsername())
                .role(utilisateur.getRole())
                .build();
    }
}
