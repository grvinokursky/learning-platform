package ru.mifi.learning.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mifi.learning.platform.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
