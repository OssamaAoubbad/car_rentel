package com.carrental.car_rentel.controller;

import com.carrental.car_rentel.dto.AuthRequest;
import com.carrental.car_rentel.dto.AuthResponse;
import com.carrental.car_rentel.dto.RegisterRequest;
import com.carrental.car_rentel.dto.UserDTO.UserDTO;
import com.carrental.car_rentel.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Connexion d'un utilisateur
     * @param authRequest Email et mot de passe
     * @return Token JWT
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.login(authRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Inscription d'un nouvel utilisateur
     * @param registerRequest Informations d'inscription
     * @return Token JWT
     */
    /*
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        AuthResponse response = authService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
*/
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

    /*
    @GetMapping("/validate")
    public ResponseEntity<String> validateToken() {
        return ResponseEntity.ok("Token valide");
    }
    */
}