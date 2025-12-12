package vn.Duc.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.Duc.model.User;

import java.util.Optional;

/**
 * Repository for User entity.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}