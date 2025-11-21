package com.carrental.car_rentel;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import javax.crypto.SecretKey;

import com.carrental.car_rentel.model.User;
import com.carrental.car_rentel.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarRentelApplication implements CommandLineRunner {
    @Autowired
    private JWTUtil jwtUtil ;
    @Override
    public void run(String... args) throws Exception {

        User user=new User();
        user.setUsername("ossama aoubbaf");
        user.setPassword("Rajawac12@");
        user.setRole("ADMIN_ROLE");

        String token = jwtUtil.generateToken(user.getUsername());
        System.out.println(token);
        String usernameFromToken= jwtUtil.extractUsername(token);
        System.out.println("user name from token "+usernameFromToken);
        if(jwtUtil.validateToken(token)) System.out.println("token valide");
        else System.out.println("token invalide");


 /*

        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        System.out.println(java.util.Base64.getEncoder().encodeToString(key.getEncoded()));
        */

    }




    public static void main(String[] args) {
        SpringApplication.run(CarRentelApplication.class, args);
    }



}
