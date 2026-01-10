package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.User;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * User repository extending BaseRepository (Inheritance)
 */
@Repository
public interface UserRepository extends BaseRepository<User> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(User.UserRole role);
}