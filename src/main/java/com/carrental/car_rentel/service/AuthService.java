package com.carrental.car_rentel.service;

import com.carrental.car_rentel.dto.AuthRequest;
import com.carrental.car_rentel.dto.AuthResponse;
import com.carrental.car_rentel.model.User;
import com.carrental.car_rentel.repository.UserRepository;
import com.carrental.car_rentel.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;



import org.springframework.security.core.AuthenticationException;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    public AuthResponse login(AuthRequest authRequest) {
        try {
            // Authentifier l'utilisateur
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getEmail(),
                            authRequest.getPassword()
                    )
            );

            // Générer le token JWT
            String token = jwtUtil.generateToken(authRequest.getEmail());

            return new AuthResponse(token, "Connexion réussie");

        } catch (AuthenticationException e) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
    }
/*
    public AuthResponse register(AuthRequest registerRequest) {
        // Vérifier si l'utilisateur existe déjà
        if (userRepository.findByUsername(registerRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        // Créer un nouvel utilisateur
        User user = new User();
        user.setUsername(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setNom(registerRequest.get());
        user.setPrenom(registerRequest.getPrenom());
        user.setRole("USER");

        userRepository.save(user);

        // Générer le token JWT
        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token, "Inscription réussie");
    }
*/
    public User getUserByEmail(String email) {
        return userRepository.findByUsername(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
}
