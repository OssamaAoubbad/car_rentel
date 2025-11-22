package com.carrental.car_rentel;
import com.carrental.car_rentel.repository.UserRepository;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import javax.crypto.SecretKey;

import com.carrental.car_rentel.model.User;
import com.carrental.car_rentel.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class CarRentelApplication implements CommandLineRunner {
    @Autowired
    private UserRepository userRepository ;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) throws Exception {

        User user=new User();
        user.setUsername("oussamaaoubbad@gmail.com");
        user.setPassword(passwordEncoder.encode("Rajawac12") );
        user.setRole("ADMIN_ROLE");
        User usersaved=userRepository.save(user);
        System.out.println(usersaved);




 /*

        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        System.out.println(java.util.Base64.getEncoder().encodeToString(key.getEncoded()));
        */

    }




    public static void main(String[] args) {
        SpringApplication.run(CarRentelApplication.class, args);
    }



}
