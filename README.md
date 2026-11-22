# books-api

REST-сервис для списка книг. Spring Boot 4.2, PostgreSQL 17, Spring Data JPA, Liquibase.

## Что нужно установить

- JDK 25
- IntelliJ IDEA или аналоги
- Docker Desktop

Проверка в терминале

```bash
java -version
docker --version
docker run hello-world
```

## Создание проекта

В IntelliJ IDEA выберите File, New, Project, Spring Boot и укажите параметры из таблицы.

| Поле | Значение |
|---|---|
| Language | Java |
| Type | Gradle - Kotlin |
| Group | com.example |
| Artifact | books-api |
| JDK и Java | 25 |
| Packaging | Jar |
| Spring Boot | 4.2.0 |
| Dependencies | Spring Web |

Мастер IDEA использует сервис [start.spring.io](https://start.spring.io). Тот же проект можно создать на сайте, скачать архив и открыть его в IDEA.

## Запуск

```bash
docker compose up -d
./gradlew bootRun
```

В Windows вместо `./gradlew` используйте `gradlew.bat`. Приложение можно запустить и из IDEA кнопкой Run у метода `main` в `BooksApiApplication`.

Приложение слушает порт 8080. Проверка

```bash
curl http://localhost:8080/hello
curl http://localhost:8080/books
```

Остальные запросы в файле `requests.http`. Его можно открыть в IDEA и запускать запросы кнопкой рядом с каждым из них.

## Профили Spring Boot

Проект содержит три файла конфигурации в `src/main/resources`:

- `application.yaml` - общие настройки приложения, Liquibase и Hibernate, профиль по умолчанию `dev`.
- `application-dev.yaml` - локальный PostgreSQL из `compose.yaml` и подробные логи для разработки.
- `application-prod.yaml` - подключение к внешней БД из переменных окружения и менее подробное логирование.

Без явного профиля запускается `dev`, поэтому локальная практика работает, как прежде:

```bash
docker compose up -d
./gradlew bootRun
```

Выбрать профиль можно в IntelliJ IDEA в поле **Active profiles** конфигурации Spring Boot, через аргумент запуска
`--spring.profiles.active=dev`, либо переменную окружения `SPRING_PROFILES_ACTIVE=dev`.

Пример запуска с профилем `prod`:

```bash
SPRING_PROFILES_ACTIVE=prod \
  DB_URL=jdbc:postgresql://db-host:5432/books \
  DB_USER=app_user DB_PASSWORD=<password> ./gradlew bootRun
```

Это пример синтаксиса для Unix-подобного терминала, а не реальный адрес/пароль. Для Windows
переменные окружения можно задать в настройках запуска IDEA. **Не храните реальные пароли в Git.**
В `application-prod.yaml` используются переменные `DB_URL`, `DB_USER`, `DB_PASSWORD`.

`@Profile("dev")` применяют к бину или `@Configuration`, если нужно создавать компонент
только при определённом профиле; для обычного выбора YAML-настроек аннотация не нужна.

## База данных

PostgreSQL запускается в контейнере `books-postgres`, параметры в `compose.yaml`.

| Параметр | Значение |
|---|---|
| Host | localhost |
| Port | 5432 |
| Database | books |
| User | books |
| Password | books |

Подключение из IDEA: панель Database, «+», Data Source, PostgreSQL, параметры из таблицы, Test Connection.

Команды

```bash
docker compose ps                    # запущен ли контейнер
docker compose logs postgres         # логи базы
docker compose stop                  # остановить
docker compose down -v               # удалить контейнер и данные
docker exec -it books-postgres psql -U books books
```

Схему создаёт Liquibase при старте приложения. Миграции лежат в
`src/main/resources/db/changelog` и включаются через корневой `changelog.xml`.

```text
db/changelog/
├── changelog.xml
├── changesets/
│   ├── 001-create-books.xml
│   └── 002-insert-books.xml
└── sql/
    ├── 001-create-books.sql
    ├── 001-drop-books.sql
    ├── 002-insert-books.sql
    └── 002-delete-books.sql
```

В проекте **ровно два changeSet**:

1. `001-create-books` - создаёт таблицу `books`; откат удаляет таблицу.
2. `002-insert-books` - добавляет три демонстрационные книги; откат удаляет эти строки.

У каждого changeSet указан отдельный SQL-файл для применения (`sqlFile`) и для отката
(`rollback` + `sqlFile`). Liquibase применяет changeSet по порядку и записывает их в
таблицу `databasechangelog`. `ddl-auto: validate` только сверяет схему с сущностями.

Атрибут `logicalFilePath` сохраняет прежний путь регистрации миграций при переносе
changeSet из общего changelog в отдельные XML-файлы. Это важно для баз, где миграции
уже применялись. Не изменяйте выполненные SQL-миграции в работающем проекте:
для дальнейших изменений создавайте новый changeSet.

## API

| Метод | Путь | Ответ |
|---|---|---|
| GET | `/books` | 200, список книг |
| GET | `/books/{id}` | 200, книга или 404 |
| POST | `/books` | 201, созданная книга |
| DELETE | `/books/{id}` | 204 или 404 |

Тело запроса на создание

```json
{
  "title": "Head First Java",
  "author": "Kathy Sierra",
  "publishedYear": 2022
}
```

## Частые ошибки

| Ошибка | Причина |
|---|---|
| `Failed to configure a DataSource: 'url' attribute is not specified` | Не задан `spring.datasource.url` в настройках активного профиля |
| `Connection to localhost:5432 refused` | Контейнер с базой не запущен |
| `password authentication failed for user "books"` | На порту 5432 работает другой PostgreSQL. Остановите его или поменяйте порт в `compose.yaml` и `application-dev.yaml` |
| `Port 8080 was already in use` | Приложение уже запущено в другом окне |
| `Schema-validation: missing table [books]` | Миграция не выполнилась или поле сущности не совпадает с колонкой |
| `contextLoads` падает при `./gradlew build` | Тест поднимает приложение целиком, ему нужна запущенная база |
