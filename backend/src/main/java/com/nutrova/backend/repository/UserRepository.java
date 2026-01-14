package com.nutrova.backend.repository;

import com.nutrova.backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsernameOrEmail(String username, String email);

    Optional<User> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    
    Boolean existsByUsername(String username);

    Boolean existsByUsernameIgnoreCase(String username);
    
    Boolean existsByEmail(String email);

    Boolean existsByEmailIgnoreCase(String email);
}
