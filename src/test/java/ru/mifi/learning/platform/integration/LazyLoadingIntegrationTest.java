package ru.mifi.learning.platform.integration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import ru.mifi.learning.platform.entity.Category;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.repository.CourseRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LazyLoadingIntegrationTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldThrowLazyInitializationExceptionOutsideTransaction() {
        Course course = createCourseWithModule();

        Course loaded = courseRepository.findById(course.getId()).orElseThrow();

        assertThatThrownBy(() -> loaded.getModules().size())
                .isInstanceOf(LazyInitializationException.class);
    }

    private Course createCourseWithModule() {
        return transactionTemplate.execute(status -> {
            User teacher = new User();
            teacher.setEmail("lazy.teacher." + UUID.randomUUID() + "@example.com");
            teacher.setName("Lazy Teacher");
            teacher.setRole(User.Role.TEACHER);
            entityManager.persist(teacher);

            Category category = new Category();
            category.setName("Lazy Category " + UUID.randomUUID());
            entityManager.persist(category);

            Course course = new Course();
            course.setTitle("Lazy Course");
            course.setDescription("Description");
            course.setTeacher(teacher);
            course.setCategory(category);
            entityManager.persist(course);

            Module module = new Module();
            module.setCourse(course);
            module.setTitle("Module 1");
            module.setOrderIndex(1);
            module.setDescription("Module description");
            entityManager.persist(module);

            course.getModules().add(module);

            return course;
        });
    }
}
