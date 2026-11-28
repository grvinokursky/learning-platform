package ru.mifi.learning.platform.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import ru.mifi.learning.platform.entity.AnswerOption;
import ru.mifi.learning.platform.entity.Course;
import ru.mifi.learning.platform.entity.Module;
import ru.mifi.learning.platform.entity.Question;
import ru.mifi.learning.platform.entity.Quiz;
import ru.mifi.learning.platform.entity.QuizSubmission;
import ru.mifi.learning.platform.entity.User;
import ru.mifi.learning.platform.integration.support.AbstractIntegrationTest;
import ru.mifi.learning.platform.service.QuizService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class QuizIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private QuizService quizService;

    @Test
    void shouldCreateQuizWithQuestionsAndOptions() {
        User teacher = createTeacher("teacher.quiz.create@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");

        Quiz saved = quizRepository.save(buildQuiz(module, "Quiz 1"));

        assertThat(saved.getId()).isNotNull();

        Quiz reloaded = quizRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("Quiz 1");
        assertThat(reloaded.getQuestions()).hasSize(2);
        assertThat(reloaded.getQuestions()).allSatisfy(q -> {
            assertThat(q.getOptions()).hasSize(2);
            assertThat(q.getOptions()).anyMatch(AnswerOption::isCorrect);
            assertThat(q.getOptions()).anyMatch(o -> !o.isCorrect());
        });
    }

    @ParameterizedTest(name = "q1={0}, q2={1} => score {2}")
    @CsvSource({
            "true,  true,  100",
            "true,  false, 50",
            "false, true,  50",
            "false, false, 0"
    })
    void shouldScoreQuizCorrectly(boolean q1Correct, boolean q2Correct, int expectedScore) {
        User teacher = createTeacher("teacher.quiz.score." + q1Correct + q2Correct + "@example.com");
        User student = createStudent("student.quiz.score." + q1Correct + q2Correct + "@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Quiz quiz = quizRepository.save(buildQuiz(module, "Scoring quiz"));

        Question q1 = quiz.getQuestions().get(0);
        Question q2 = quiz.getQuestions().get(1);

        Map<Long, Long> answers = new HashMap<>();
        answers.put(q1.getId(), q1Correct ? correctOptionId(q1) : wrongOptionId(q1));
        answers.put(q2.getId(), q2Correct ? correctOptionId(q2) : wrongOptionId(q2));

        QuizSubmission submission = quizService.takeQuiz(student.getId(), quiz.getId(), answers);

        assertThat(submission.getId()).isNotNull();
        assertThat(submission.getScore()).isEqualTo(expectedScore);
    }

    @Test
    void shouldReturnSubmissionsByStudentAndByQuiz() {
        User teacher = createTeacher("teacher.quiz.list@example.com");
        User student1 = createStudent("student1.quiz.list@example.com");
        User student2 = createStudent("student2.quiz.list@example.com");
        Course course = createCourse(teacher);
        Module module = createModule(course, "Module 1");
        Quiz quiz = quizRepository.save(buildQuiz(module, "Listing quiz"));

        Question q1 = quiz.getQuestions().get(0);
        Question q2 = quiz.getQuestions().get(1);

        quizService.takeQuiz(student1.getId(), quiz.getId(), allAnswers(q1, q2, true, true));
        quizService.takeQuiz(student2.getId(), quiz.getId(), allAnswers(q1, q2, false, false));

        List<QuizSubmission> byQuiz = quizSubmissionRepository.findByQuizId(quiz.getId());
        assertThat(byQuiz).hasSize(2);

        assertThat(quizSubmissionRepository.findByStudentId(student1.getId()))
                .singleElement()
                .satisfies(s -> assertThat(s.getScore()).isEqualTo(100));

        assertThat(quizSubmissionRepository.findByStudentId(student2.getId()))
                .singleElement()
                .satisfies(s -> assertThat(s.getScore()).isEqualTo(0));
    }

    private Quiz buildQuiz(Module module, String title) {
        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(title);
        quiz.setTimeLimit(30);
        quiz.getQuestions().add(buildQuestion(quiz, "2 + 2 = ?", "4", "5"));
        quiz.getQuestions().add(buildQuestion(quiz, "3 + 3 = ?", "6", "7"));
        return quiz;
    }

    private Question buildQuestion(Quiz quiz, String text, String correctText, String wrongText) {
        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(text);
        question.setType(Question.QuestionType.SINGLE_CHOICE);

        AnswerOption correct = new AnswerOption();
        correct.setQuestion(question);
        correct.setText(correctText);
        correct.setCorrect(true);

        AnswerOption wrong = new AnswerOption();
        wrong.setQuestion(question);
        wrong.setText(wrongText);
        wrong.setCorrect(false);

        question.getOptions().add(correct);
        question.getOptions().add(wrong);
        return question;
    }

    private Long correctOptionId(Question question) {
        return question.getOptions().stream()
                .filter(AnswerOption::isCorrect)
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private Long wrongOptionId(Question question) {
        return question.getOptions().stream()
                .filter(o -> !o.isCorrect())
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private Map<Long, Long> allAnswers(Question q1, Question q2, boolean c1, boolean c2) {
        Map<Long, Long> answers = new HashMap<>();
        answers.put(q1.getId(), c1 ? correctOptionId(q1) : wrongOptionId(q1));
        answers.put(q2.getId(), c2 ? correctOptionId(q2) : wrongOptionId(q2));
        return answers;
    }
}
