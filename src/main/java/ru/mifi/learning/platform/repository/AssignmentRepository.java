package ru.mifi.learning.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mifi.learning.platform.entity.Assignment;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByLessonId(Long lessonId);
}
