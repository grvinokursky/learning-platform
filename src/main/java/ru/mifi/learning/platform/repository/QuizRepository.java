package ru.mifi.learning.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mifi.learning.platform.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}
