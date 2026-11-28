# Learning Platform

Учебная платформа на Spring Boot: курсы, модули, уроки, задания, тесты, отзывы. Доступ к данным - через Hibernate/JPA в PostgreSQL. REST API и веб-интерфейс не реализованы. Работа с системой идёт через сервисный слой.

## Стек технологий

- Java
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- Docker / Docker Compose

## Архитектура

Многослойная:
- **entity** - JPA-сущности.
- **repository** - интерфейсы Spring Data JPA (CRUD + кастомные методы).
- **service** - бизнес-логика в `@Transactional`-методах.

### Структура проекта
- `src/main/java/ru/mifi/learning/platform/`
  - `entity/` сущности
  - `repository/` репозитории
  - `service/` сервисы
- `src/test/java/java/ru/mifi/learning/integration/` интеграционные тесты

## Использование (вместо REST API)

CRUD и бизнес-логика доступны через `@Service`-бины (внедряются в тесты или вызываются программно):
- `CourseService`: `createCourse`, `addModule`, `addLesson`, `getCourseWithModules`
- `EnrollmentService`: `enrollStudent`, `unenrollStudent` 
- `AssignmentService`: `createAssignment`, `submitAssignment`, `gradeSubmission`
- `QuizService`: `takeQuiz`

Все коллекции используют `FetchType.LAZY`.

## Тестирование

5 интеграционных тестов (`@SpringBootTest` с реальным PostgreSQL):
- `CourseCrudIntegrationTest`
- `EnrollmentIntegrationTest`
- `AssignmentIntegrationTest`
- `QuizIntegrationTest`
- `LazyLoadingIntegrationTest`

Тесты с `@Transactional` откатывают изменения. `LazyLoadingIntegrationTest` коммитит данные намеренно.

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`):
- **`build-and-test`**: запускает тесты в Docker (`docker compose --profile test up`). Возвращает код ошибки, если тесты упали.
- **`deploy`**: smoke-test production-образа (сборка стадии runtime, запуск, ожидание успешного старта).
