package ru.mifi.learning.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mifi.learning.platform.entity.*;
import ru.mifi.learning.platform.repository.QuizRepository;
import ru.mifi.learning.platform.repository.QuizSubmissionRepository;
import ru.mifi.learning.platform.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;

    @Transactional
    public QuizSubmission takeQuiz(Long studentId, Long quizId, Map<Long, Long> answers) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        int correctCount = 0;
        List<Question> questions = quiz.getQuestions();
        for (Question question : questions) {
            Long selectedOptionId = answers.get(question.getId());
            if (selectedOptionId != null) {
                boolean isCorrect = question.getOptions().stream()
                        .filter(AnswerOption::isCorrect)
                        .anyMatch(opt -> opt.getId().equals(selectedOptionId));
                if (isCorrect) correctCount++;
            }
        }
        int score = questions.isEmpty() ? 0 : (correctCount * 100) / questions.size();

        QuizSubmission submission = new QuizSubmission();
        submission.setStudent(student);
        submission.setQuiz(quiz);
        submission.setScore(score);
        submission.setTakenAt(LocalDateTime.now());
        return quizSubmissionRepository.save(submission);
    }
}
