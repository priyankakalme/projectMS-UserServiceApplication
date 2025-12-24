package com.UserServiceApplication.repo;

import com.UserServiceApplication.entity.ResetToken;
import com.UserServiceApplication.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResetTokenRepository extends JpaRepository<ResetToken,String> {
    Optional<ResetToken> findByToken(String token);
}
