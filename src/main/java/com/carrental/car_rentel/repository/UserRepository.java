package com.carrental.car_rentel.repository;

import com.carrental.car_rentel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByActivationToken(String token);
    Optional<User> findByResetToken(String token); //

}
