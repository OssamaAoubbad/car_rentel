package com.carrental.car_rentel.controller;

import com.carrental.car_rentel.dto.AuthRequest;
import com.carrental.car_rentel.dto.AuthResponse;
import com.carrental.car_rentel.dto.RegisterRequest;
import com.carrental.car_rentel.dto.UserDTO.UserDTO;
import com.carrental.car_rentel.dto.password.ForgotPasswordRequest;
import com.carrental.car_rentel.dto.password.ResetPasswordRequest;
import com.carrental.car_rentel.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Connexion d'un utilisateur
     * @author OSSAMA AOUBBAD
     * @param authRequest Email et mot de passe
     * @return Token JWT
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.login(authRequest);
        System.out.println(response);
        return ResponseEntity.ok(response);
    }

    /**
     * 
     *
     * Inscription d'un nouvel utilisateur
     * @param registerRequest Informations d'inscription
     * @return Token JWT
     */

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        AuthResponse response = authService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupérer le profil de l'utilisateur connecté
     * @return Informations de l'utilisateur
     */
    /*
    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        UserDTO userDTO = authService.getUserByEmail(email);
        return ResponseEntity.ok(userDTO);
    }
*/
    /**
     * Vérifier si le token est valide
     * @return Message de confirmation
     */


    @GetMapping("/validate")
    public ResponseEntity<String> validateToken(@RequestParam("token") String token) {
        String m =authService.validerCompte(token);
        if (m.contains("invalide")) {
            return ResponseEntity.badRequest().body(m);
        }
        return ResponseEntity.ok(m);
    }


    @PostMapping("/resend-verification")
    public ResponseEntity<String> renvoyerVerification(@RequestParam("email") String email) {
        String message = authService.renvoyerToken(email);
        if (message.contains("introuvable") || message.contains("déjà activé")) {
            return ResponseEntity.badRequest().body(message);
        }
        return ResponseEntity.ok(message);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        Map<String, String> response = new HashMap<>();

        try {
            String message = authService.forgotPassword(request.getEmail());


            response.put("message",
                    "Si un compte est associé à cet email, vous recevrez un lien de réinitialisation dans quelques minutes.");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            //log.error("Erreur lors de la demande de réinitialisation pour: {}",
                   // request.getEmail(), e);

            // Même en cas d'erreur, on ne révèle rien
            response.put("message",
                    "Si un compte est associé à cet email, vous recevrez un lien de réinitialisation dans quelques minutes.");

            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        Map<String, String> response = new HashMap<>();

        try {
            // Vérifier que les mots de passe correspondent
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                response.put("message", "Les mots de passe ne correspondent pas");
                return ResponseEntity.badRequest().body(response);
            }

            // Réinitialiser le mot de passe
            String message = authService.resetPassword(
                    request.getToken(),
                    request.getNewPassword()
            );

            if (message.contains("invalide") || message.contains("expiré")) {
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            response.put("message", message);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
           // log.error("Erreur lors de la réinitialisation du mot de passe", e);
            response.put("message", "Une erreur est survenue lors de la réinitialisation");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}