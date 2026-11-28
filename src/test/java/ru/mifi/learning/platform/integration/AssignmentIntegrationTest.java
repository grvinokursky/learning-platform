package ru.mifi.learning.platform.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Commit;
import ru.mifi.learning.platform.entity.Assignment;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Lesson;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.entity.Submission;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.integration.support.AbstractIntegrationTest;
import ru.mifi.learning.platform.service.AssignmentService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssignmentIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AssignmentService assignmentService;

    @Test
    void shouldCreateAndReadAssignment() {
        User teacher = createTeacher("teacher.assign.create@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Lesson lesson = createLesson(module, "Lesson 1");

        Assignment assignment = assignmentService.createAssignment(
                lesson.getId(), "HW #1", "Solve the task",
                LocalDate.now().plusDays(7), 100);

        assertThat(assignment.getId()).isNotNull();

        Assignment reloaded = assignmentRepository.findById(assignment.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("HW #1");
        assertThat(reloaded.getMaxScore()).isEqualTo(100);
        assertThat(reloaded.getLesson().getId()).isEqualTo(lesson.getId());

        assertThat(assignmentRepository.findByLessonId(lesson.getId())).hasSize(1);
    }

    @Test
    void shouldSubmitGradeAndListSubmissions() {
        User teacher = createTeacher("teacher.assign.grade@example.com");
        User student1 = createStudent("student1.assign@example.com");
        User student2 = createStudent("student2.assign@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Lesson lesson = createLesson(module, "Lesson 1");
        Assignment assignment = createAssignment(lesson, "HW #2");

        Submission sub1 = assignmentService.submitAssignment(student1.getId(), assignment.getId(), "Answer 1");
        assignmentService.submitAssignment(student2.getId(), assignment.getId(), "Answer 2");

        assertThat(sub1.getId()).isNotNull();
        assertThat(sub1.getSubmittedAt()).isNotNull();
        assertThat(sub1.getScore()).isNull();

        Submission graded = assignmentService.gradeSubmission(sub1.getId(), 90, "Good job");
        assertThat(graded.getScore()).isEqualTo(90);
        assertThat(graded.getFeedback()).isEqualTo("Good job");

        assertThat(submissionRepository.findByAssignmentId(assignment.getId())).hasSize(2);
        assertThat(submissionRepository.findByStudentId(student1.getId()))
                .singleElement()
                .satisfies(s -> assertThat(s.getScore()).isEqualTo(90));
    }

    @Test
    void shouldPreventDuplicateSubmission() {
        User teacher = createTeacher("teacher.assign.dup@example.com");
        User student = createStudent("student.assign.dup@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Lesson lesson = createLesson(module, "Lesson 1");
        Assignment assignment = createAssignment(lesson, "HW #3");

        assignmentService.submitAssignment(student.getId(), assignment.getId(), "First");

        assertThatThrownBy(() ->
                assignmentService.submitAssignment(student.getId(), assignment.getId(), "Second"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already submitted");

        assertThat(submissionRepository.findByAssignmentId(assignment.getId())).hasSize(1);
    }
}
