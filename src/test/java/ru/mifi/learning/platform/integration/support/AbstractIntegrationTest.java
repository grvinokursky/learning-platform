package ru.mifi.learning.platform.integration.support;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.mifi.learning.platform.entity.Assignment;
import ru.mifi.learning.platform.entity.Category;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Lesson;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.repository.AssignmentRepository;
import ru.mifi.learning.platform.repository.CourseRepository;
import ru.mifi.learning.platform.repository.EnrollmentRepository;
import ru.mifi.learning.platform.repository.QuizRepository;
import ru.mifi.learning.platform.repository.QuizSubmissionRepository;
import ru.mifi.learning.platform.repository.SubmissionRepository;
import ru.mifi.learning.platform.repository.UserRepository;

import java.time.LocalDate;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
public abstract class AbstractIntegrationTest {

    @Autowired protected UserRepository userRepository;
    @Autowired protected CourseRepository courseRepository;
    @Autowired protected EnrollmentRepository enrollmentRepository;
    @Autowired protected AssignmentRepository assignmentRepository;
    @Autowired protected SubmissionRepository submissionRepository;
    @Autowired protected QuizRepository quizRepository;
    @Autowired protected QuizSubmissionRepository quizSubmissionRepository;

    @PersistenceContext protected EntityManager entityManager;

    protected User createTeacher(String email) {
        return createUser(email, "Teacher " + email, User.Role.TEACHER);
    }

    protected User createStudent(String email) {
        return createUser(email, "Student " + email, User.Role.STUDENT);
    }

    protected User createUser(String email, String name, User.Role role) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setRole(role);
        return userRepository.save(user);
    }

    protected Category createCategory() {
        Category category = new Category();
        category.setName("Category-" + UUID.randomUUID());
        entityManager.persist(category);
        return category;
    }

    protected Course createCourse(User teacher) {
        return createCourse(teacher, "Course-" + UUID.randomUUID(), "Description");
    }

    protected Course createCourse(User teacher, String title, String description) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        course.setCategory(createCategory());
        return courseRepository.save(course);
    }

    protected Module createModule(Course course, String title) {
        Module module = new Module();
        module.setCourse(course);
        module.setTitle(title);
        module.setOrderIndex(1);
        module.setDescription("Module description");
        entityManager.persist(module);
        course.getModules().add(module);
        return module;
    }

    protected Lesson createLesson(Module module, String title) {
        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(title);
        lesson.setContent("Content of " + title);
        lesson.setVideoUrl("https://example.com/video");
        entityManager.persist(lesson);
        module.getLessons().add(lesson);
        return lesson;
    }

    protected Assignment createAssignment(Lesson lesson, String title) {
        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(title);
        assignment.setDescription("Description of " + title);
        assignment.setDueDate(LocalDate.now().plusDays(7));
        assignment.setMaxScore(100);
        return assignmentRepository.save(assignment);
    }
}
