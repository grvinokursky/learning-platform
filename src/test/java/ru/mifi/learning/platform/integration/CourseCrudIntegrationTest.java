package ru.mifi.learning.platform.integration;

import org.junit.jupiter.api.Test;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Lesson;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.integration.support.AbstractIntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;

class CourseCrudIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldCreateAndReadCourse() {
        User teacher = createTeacher("teacher.course.create@example.com");
        Course course = createCourse(teacher, "Java Basics", "Intro to Java");

        assertThat(course.getId()).isNotNull();

        Course found = courseRepository.findById(course.getId()).orElseThrow();
        assertThat(found.getTitle()).isEqualTo("Java Basics");
        assertThat(found.getDescription()).isEqualTo("Intro to Java");
        assertThat(found.getTeacher().getId()).isEqualTo(teacher.getId());
        assertThat(found.getCategory()).isNotNull();
        assertThat(found.getCategory().getId()).isNotNull();
    }

    @Test
    void shouldAddModuleAndLessonAndReadWithJoinFetch() {
        User teacher = createTeacher("teacher.course.modules@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        createLesson(module, "Lesson 1");
        createLesson(module, "Lesson 2");

        Course withModules = courseRepository.findByIdWithModules(course.getId());

        assertThat(withModules).isNotNull();
        assertThat(withModules.getModules()).hasSize(1);
        Module loaded = withModules.getModules().get(0);
        assertThat(loaded.getTitle()).isEqualTo("Module 1");
        assertThat(loaded.getLessons()).hasSize(2);
        assertThat(loaded.getLessons())
                .extracting(Lesson::getTitle)
                .containsExactlyInAnyOrder("Lesson 1", "Lesson 2");
    }

    @Test
    void shouldUpdateCourse() {
        User teacher = createTeacher("teacher.course.update@example.com");
        Course course = createCourse(teacher, "Old Title", "Old Description");

        Course managed = courseRepository.findById(course.getId()).orElseThrow();
        managed.setTitle("New Title");
        managed.setDescription("New Description");
        managed.setDuration("6 weeks");
        courseRepository.save(managed);
        entityManager.flush();
        entityManager.clear();

        Course reloaded = courseRepository.findById(course.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("New Title");
        assertThat(reloaded.getDescription()).isEqualTo("New Description");
        assertThat(reloaded.getDuration()).isEqualTo("6 weeks");
    }

    @Test
    void shouldCascadeDeleteModulesAndLessonsWithCourse() {
        User teacher = createTeacher("teacher.course.delete@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Lesson lesson = createLesson(module, "Lesson 1");

        Long courseId = course.getId();
        Long moduleId = module.getId();
        Long lessonId = lesson.getId();

        courseRepository.delete(course);
        entityManager.flush();
        entityManager.clear();

        assertThat(courseRepository.findById(courseId)).isEmpty();
        assertThat(entityManager.find(Module.class, moduleId)).isNull();
        assertThat(entityManager.find(Lesson.class, lessonId)).isNull();
    }
}
