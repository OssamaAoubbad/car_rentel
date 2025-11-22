package com.carrental.car_rentel.service;

import com.carrental.car_rentel.dto.AuthRequest;
import com.carrental.car_rentel.dto.AuthResponse;
import com.carrental.car_rentel.dto.RegisterRequest;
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

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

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
    @Autowired
    private EmailService emailService;

    public AuthResponse login(AuthRequest authRequest) {
        try {
            // Authentifier l'utilisateur
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getEmail(),
                            authRequest.getPassword()
                    )
            );

            // Récupérer l'utilisateur depuis la base
            User user = userRepository.findByUsername(authRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            // Vérifier si le compte est activé
            if (!user.isEnabled()) {
                throw new RuntimeException("Votre compte n'a pas été activé. Vérifiez votre email.");
            }

            // Générer le token JWT
            String token = jwtUtil.generateToken(authRequest.getEmail());

            return new AuthResponse(token, "Connexion réussie");

        } catch (AuthenticationException e) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
    }




    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.findByUsername(registerRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        User user = new User();
        user.setUsername(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setNom(registerRequest.getNom());
        user.setPrenom(registerRequest.getPrenom());
        user.setRole("USER");

        // Générer un token de vérification unique
        String verificationToken = UUID.randomUUID().toString();
        user.setActivationToken(verificationToken);
        user.setEnabled(false);

        userRepository.save(user);

        // Envoyer email de validation
        emailService.sendConfirmationEmail(user.getUsername(),user.getNom()+" "+user.getPrenom(), verificationToken);

        // Générer le token JWT (optionnel avant validation)
        String token = jwtUtil.generateToken(user.getUsername());

        return new AuthResponse(token, "Inscription réussie, veuillez vérifier votre email");
    }


    public  String validerCompte(String token){
        Optional<User> userOptional =userRepository.findByActivationToken(token);
        if(userOptional.isEmpty()){
            return "token invalide ou expire";
        }
        User user = userOptional.get();
        user.setEnabled(true);
        user.setActivationToken(null);
        userRepository.save(user);
        return "compte valider avec succes";
    }
    public String renvoyerToken(String email) {
        Optional<User> userOptional = userRepository.findByUsername(email);
        if (userOptional.isEmpty()) {
            return "Utilisateur introuvable !";
        }

        User user = userOptional.get();

        if (user.isEnabled()) {
            return "Compte déjà activé !";
        }

        // Générer un nouveau token
        String newToken = UUID.randomUUID().toString();
        user.setActivationToken(newToken);
        user.setVerificationTokenExpiryDate(LocalDateTime.now().plusHours(24));
        userRepository.save(user);

        // Envoyer l'email
        emailService.sendConfirmationEmail(user.getUsername(),user.getNom()+" "+user.getPrenom(), newToken);

        return "Un nouveau lien de validation a été envoyé à votre email !";
    }

    // --- Méthode pour demander un token de reset password ---
    public String forgotPassword(String email) {
        Optional<User> userOptional = userRepository.findByUsername(email);
        if (userOptional.isEmpty()) {
            return "Utilisateur introuvable !";
        }

        User user = userOptional.get();
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiryDate(LocalDateTime.now().plusHours(1)); // token valide 1h
        userRepository.save(user);

        emailService.sendResetPasswordEmail(user.getUsername(),user.getNom()+" "+user.getPrenom(), resetToken);

        return "Lien de réinitialisation envoyé à votre email !";
    }

    public String resetPassword(String token, String newPassword) {
        Optional<User> userOptional = userRepository.findByResetToken(token);
        if (userOptional.isEmpty()) {
            return "Token invalide !";
        }

        User user = userOptional.get();
        if (user.getResetTokenExpiryDate() == null || user.getResetTokenExpiryDate().isBefore(LocalDateTime.now())) {
            return "Token expiré !";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiryDate(null);
        userRepository.save(user);

        return "Mot de passe réinitialisé avec succès !";
    }

    public User getUserByEmail(String email) {
        return userRepository.findByUsername(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
}
