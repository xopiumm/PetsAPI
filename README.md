# Pets API

Проект на Spring Boot: REST API для учёта владельцев и их питомцев, с аутентификацией по JWT, фильтрацией и документированием через OpenAPI/Swagger.

## Технологии

- Java 21 + Spring Boot 3.2
- Spring Web, Spring Data JPA (Hibernate)
- Spring Security (JWT)
- PostgreSQL, H2
- Lombok
- OpenAPI — Swagger UI
- JUnit 5, Mockito, Spring Security Test

## Структура проекта

```
.
├─ src/
│  ├─ main/
│  │  ├─ java/ru/xopiumm/...
│  │  └─ resources/
│  └─ test/
│     ├─ java/ru/xopiumm/...
│     └─ resources/
├─ pom.xml
└─ README.md
```

Пакеты:
- `controller` — REST-контроллеры (`/auth`, `/owners`, `/pets`)
- `service` — бизнес-логика, спецификации фильтрации, мапперы DTO
- `repository` — Spring Data JPA репозитории
- `model` — сущности JPA (Owner, Pet, User и т.д.)
- `security` — JWT, фильтр, конфигурация безопасности
- `config` — конфигурационные бины и OpenAPI

## Архитектура

- Трёхслойная архитектура: Controller → Service → Repository
- DTO‑мапперы отделяют API‑контракты от доменных моделей
- Спецификации JPA для фильтрации по полям и связям
- JWT‑аутентификация: stateless, без сессий, через Authorization: Bearer
- Глобальный обработчик ошибок
