package com.mpiv.mpiv.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mpiv.mpiv.models.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "pastures")
    Optional<User> findWithPasturesByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
