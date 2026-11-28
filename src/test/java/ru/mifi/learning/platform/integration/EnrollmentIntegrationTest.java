package ru.mifi.learning.platform.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Enrollment;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.integration.support.AbstractIntegrationTest;
import ru.mifi.learning.platform.service.EnrollmentService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Test
    void shouldEnrollStudentAndReadEnrollment() {
        User teacher = createTeacher("teacher.enroll@example.com");
        User student = createStudent("student.enroll@example.com");
        Course course = createCourse(teacher);

        Enrollment enrollment = enrollmentService.enrollStudent(student.getId(), course.getId());

        assertThat(enrollment.getId()).isNotNull();
        assertThat(enrollment.getEnrollDate()).isEqualTo(LocalDate.now());
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.Status.ACTIVE);

        Enrollment found = enrollmentRepository
                .findByStudentIdAndCourseId(student.getId(), course.getId())
                .orElseThrow();
        assertThat(found.getStudent().getId()).isEqualTo(student.getId());
        assertThat(found.getCourse().getId()).isEqualTo(course.getId());

        assertThat(enrollmentRepository.findByCourseId(course.getId())).hasSize(1);
        assertThat(enrollmentRepository.findByStudentId(student.getId())).hasSize(1);
    }

    @Test
    void shouldPreventDuplicateEnrollment() {
        User teacher = createTeacher("teacher.enroll.dup@example.com");
        User student = createStudent("student.enroll.dup@example.com");
        Course course = createCourse(teacher);

        enrollmentService.enrollStudent(student.getId(), course.getId());

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student.getId(), course.getId()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already enrolled");
    }

    @Test
    void shouldUnenrollStudent() {
        User teacher = createTeacher("teacher.enroll.del@example.com");
        User student = createStudent("student.enroll.del@example.com");
        Course course = createCourse(teacher);

        enrollmentService.enrollStudent(student.getId(), course.getId());
        enrollmentService.unenrollStudent(student.getId(), course.getId());

        assertThat(enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId()))
                .isFalse();
    }
}
