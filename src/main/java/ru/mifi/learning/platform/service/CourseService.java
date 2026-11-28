package ru.mifi.learning.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mifi.learning.platform.entity.*;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.repository.CourseRepository;
import ru.mifi.learning.platform.repository.UserRepository;
import ru.mifi.learning.platform.entity.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Course createCourse(String title, String description, Long categoryId, Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Category category = entityManager.find(Category.class, categoryId);
        if (category == null) throw new RuntimeException("Category not found");

        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        course.setCategory(category);
        return courseRepository.save(course);
    }

    @Transactional
    public Module addModule(Long courseId, String title, int orderIndex, String description) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        Module module = new Module();
        module.setCourse(course);
        module.setTitle(title);
        module.setOrderIndex(orderIndex);
        module.setDescription(description);
        entityManager.persist(module);
        return module;
    }

    @Transactional
    public Lesson addLesson(Long moduleId, String title, String content, String videoUrl) {
        Module module = entityManager.find(Module.class, moduleId);
        if (module == null) throw new RuntimeException("Module not found");
        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);
        entityManager.persist(lesson);
        return lesson;
    }

    @Transactional(readOnly = true)
    public Course getCourseWithModules(Long courseId) {
        return courseRepository.findByIdWithModules(courseId);
    }
}
