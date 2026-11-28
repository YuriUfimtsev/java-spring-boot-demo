# books-api

Каталог книг с REST и GraphQL API. Spring Boot 4.2, PostgreSQL 17, Spring Data JPA, Liquibase.

## Запуск и проверка

Для запуска нужен JDK 25. Из корня проекта выполните `./gradlew bootRun --args="--spring.profiles.active=classroom"`. Этот профиль использует H2 в памяти. Для работы с PostgreSQL 17 запустите `docker compose up -d postgres`, затем `./gradlew bootRun`. В PowerShell используйте `.\gradlew.bat` вместо `./gradlew`.

Swagger UI доступен по адресу <http://localhost:8080/swagger-ui/index.html>. В нём можно выбрать OpenAPI-описание, построенное по контроллерам, или контракт из `/contracts/books.yaml`. GraphQL принимает POST-запросы на `/graphql`. Примеры запросов для создания и чтения книги лежат в `demo/graphql/`.

Команда `./gradlew test` запускает тесты с H2. Команда `./gradlew postgresTest` проверяет создание и чтение книги на PostgreSQL 17 через Testcontainers. Для неё нужен запущенный Docker.

## API

| Метод | Путь | Ответ |
|---|---|---|
| GET | `/books` | 200, список книг |
| GET | `/books/{id}` | 200, книга или 404 |
| POST | `/books` | 201, созданная книга |
| DELETE | `/books/{id}` | 204 или 404 |

Тело POST-запроса на создание книги

```json
{
  "title": "Head First Java",
  "author": "Kathy Sierra",
  "publishedYear": 2022
}
```
