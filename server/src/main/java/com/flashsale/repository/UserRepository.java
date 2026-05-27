// server/src/main/java/com/flashsale/repository/UserRepository.java

package com.flashsale.repository;

import com.flashsale.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Used by AuthService (Phase 2) during login.
     */
    Optional<User> findByUsername(String username);
}