# books-api

REST-сервис для списка книг. Spring Boot 4.2, PostgreSQL 17, Spring Data JPA, Liquibase.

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
