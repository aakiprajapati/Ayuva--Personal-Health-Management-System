package com.ayuva.ayuva.repository;

import com.ayuva.ayuva.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {
    //checking for existing emails
    boolean existsByEmail(String email);

    //to find users by email during login
    Optional<Users> findByEmail(String email);
}
