# TrackFit

Веб-приложение для учёта тренировок: типы тренировок, упражнения, целевые мышцы и рабочие подходы.
Каждый аккаунт работает только со своими данными — чужие записи недоступны даже по прямому идентификатору.

## Возможности

- Регистрация и вход по имени пользователя и паролю.
- «Запомнить меня»: сессия восстанавливается после перезапуска браузера.
- Смена имени пользователя и пароля (требуется текущий пароль).
- Полная изоляция данных по владельцу для всех сущностей.
- Автоматическое обновление CSRF-токена — страницу не нужно перезагружать после входа или ошибки.
- Адаптивный интерфейс со светлой и тёмной темой.
- Вкладка «О проекте»: порядок заполнения справочников и правила удаления записей.

## Стек

- Java 25, Spring Boot 4.2
- Spring Web MVC, Spring Data JPA, Spring Security
- PostgreSQL 17, Flyway
- HTML/CSS/JavaScript без сборщика
- JUnit 5, AssertJ, Testcontainers

## Требования

- JDK 25 или новее
- Docker (PostgreSQL и интеграционные тесты)

## Локальный запуск

```powershell
docker compose up -d --wait
.\mvnw.cmd spring-boot:run
```

На Linux/macOS:

```bash
docker compose up -d --wait
./mvnw spring-boot:run
```

Приложение доступно по адресу <http://localhost:8080>. При первом запуске Flyway создаёт схему,
Hibernate проверяет её соответствие сущностям (`ddl-auto=validate`).

Dev-база имеет фиксированные параметры: база `trackfit`, пользователь `postgres`, пароль `postgres`,
порт `5432`. Они заданы прямо в `docker-compose.yml` и совпадают с умолчаниями приложения
(`application.properties`), поэтому штатные команды выше работают без дополнительных настроек.
Файл `.env` относится только к `docker-compose.prod.yml` и на dev-запуск не влияет.

Если dev-база уже была создана с другими учётными данными (например, остался старый volume),
приложение завершится с ошибкой `password authentication failed`. Варианты решения:

- пересоздать локальную базу (данные dev-базы будут удалены): `docker compose down -v`, затем снова
  `docker compose up -d --wait`;
- либо оставить базу как есть и передать приложению её фактические реквизиты (пример для
  параметров из `docker-compose.yml`):

  ```powershell
  $env:DB_URL = 'jdbc:postgresql://localhost:5432/trackfit'
  $env:DB_USERNAME = 'postgres'
  $env:DB_PASSWORD = 'postgres'
  ```

Для dev-запуска не нужен `COOKIE_SECURE=true`: по HTTP cookie с флагом `Secure` не сохраняется,
и вход в аккаунт не работает. В default-профиле флаг выключен по умолчанию.

## Тестовые данные

Чтобы посмотреть интерфейс на реальных объёмах данных, наполните dev-базу скриптом:

```powershell
.\seed-demo-data.ps1
```

Скрипт создаёт (или обновляет) аккаунт `demo` с паролем `demo12345` и заполняет его данными за
последние полгода: 7 групп мышц, 18 упражнений, 4 типа тренировок, 60 тренировок и около 800 подходов.
Повторный запуск удаляет данные аккаунта `demo` и создаёт их заново; остальные аккаунты не
затрагиваются. Пароль можно изменить: `.\seed-demo-data.ps1 -Password 'my-password'`.

Скрипт работает только с dev-базой из `docker-compose.yml` и откажется работать, если запущен
prod-контейнер `trackfit-app`. Схема должна быть уже создана, поэтому приложение нужно хотя бы раз
запустить до этого. На Linux/macOS используйте `pwsh ./seed-demo-data.ps1`.

## Тесты

```powershell
.\mvnw.cmd verify
```

Интеграционные тесты поднимают PostgreSQL 17 в Testcontainers и проверяют регистрацию, вход,
смену аккаунта, CSRF, «запомнить меня» и изоляцию данных между пользователями.

## Сборка

```powershell
.\mvnw.cmd clean package
```

Готовый исполняемый jar: `target/trackfit-1.0.0.jar`.

```powershell
java -jar target/trackfit-1.0.0.jar
```

## Конфигурация

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/trackfit` | JDBC-адрес базы |
| `DB_USERNAME` | `postgres` | Пользователь базы |
| `DB_PASSWORD` | `postgres` | Пароль базы |
| `REMEMBER_ME_KEY` | dev-значение | Ключ подписи remember-me; в production обязателен |
| `REMEMBER_ME_DAYS` | `30` | Срок жизни remember-me |
| `COOKIE_SECURE` | `false` (prod: `true`) | Передавать cookie только по HTTPS |
| `SERVER_PORT` | `8080` | Порт приложения |

## Production

1. Скопируйте `.env.example` в `.env` и заполните значения:

   ```bash
   cp .env.example .env
   ```

   `REMEMBER_ME_KEY` должен быть длинной случайной строкой. `COOKIE_SECURE=true` требует HTTPS:
   приложение должно стоять за reverse proxy (nginx, Caddy, Traefik), который терминирует TLS.
   Для локальной проверки по HTTP установите `COOKIE_SECURE=false`.

   Для production используйте отдельную чистую базу (новый volume или внешний PostgreSQL):
   учётные данные из `.env` применяются только при создании volume. `docker-compose.prod.yml`
   использует те же имена контейнера и volume, что и dev-конфигурация, поэтому dev и prod нельзя
   держать на одной машине одновременно. Если prod-база должна быть отдельной, перед первым
   prod-запуском удалите dev-volume (`docker compose down -v`) либо подключите внешний PostgreSQL,
   поправив `DB_URL` и `depends_on` в `docker-compose.prod.yml`.

2. Запустите приложение и базу:

   ```bash
   docker compose -f docker-compose.prod.yml up -d --build
   ```

3. Проверка состояния:

   ```bash
   curl http://localhost:8080/actuator/health
   ```

Профиль `prod` (`src/main/resources/application-prod.properties`) требует `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD` и `REMEMBER_ME_KEY` из окружения, отключает Swagger UI и включает защищённые cookie.

### Запуск без Docker

```bash
java -jar trackfit-1.0.0.jar \
  --spring.profiles.active=prod
```

Все секреты передаются только через переменные окружения. Не храните их в репозитории.

## API

Базовый путь: `/api/v1`.

| Метод | Путь | Описание |
| --- | --- | --- |
| `POST` | `/auth/register` | Регистрация (`username`, `password`) |
| `POST` | `/auth/login` | Вход (form-urlencoded: `username`, `password`, `remember-me`) |
| `POST` | `/auth/logout` | Выход |
| `GET` | `/auth/me` | Текущий пользователь |
| `GET` | `/auth/csrf` | CSRF-токен в JSON |
| `PUT` | `/auth/account` | Смена имени и/или пароля |
| `GET/POST` | `/target-muscles` | Целевые мышцы |
| `GET/POST` | `/workout-types` | Типы тренировок |
| `GET/POST` | `/workouts` | Тренировки |
| `GET/POST` | `/exercises` | Упражнения |
| `GET/POST` | `/working-sets` | Рабочие подходы |
| `GET/PUT/DELETE` | `/{resource}/{id}` | Чтение, изменение и удаление записи |

Запросы, изменяющие состояние, требуют заголовок `X-XSRF-TOKEN`. Токен возвращает
`GET /api/v1/auth/csrf`:

```json
{ "token": "..." }
```

После входа и выхода токен меняется — клиент запрашивает новый автоматически.

Swagger UI доступен в dev-профиле: <http://localhost:8080/swagger-ui.html>.

## Безопасность

- Пароли хранятся в виде PBKDF2-хэшей.
- Сессионные cookie: `HttpOnly`, `SameSite=Lax`, в production — `Secure`.
- Remember-me токены хранятся в базе и отзываются при смене имени или пароля.
- CSRF-защита построена на double-submit cookie; фронтенд повторяет запрос после обновления токена.
- Все запросы к данным фильтруются по `owner_id`; доступ к чужой записи возвращает `404`.
- Ошибки не содержат stack trace; Swagger UI отключён в production.

## Миграции

Схема управляется Flyway:

- `src/main/resources/db/migration/V1__init.sql` — начальная схема.
- `src/main/resources/db/migration/V2__owner_indexes.sql` — индексы по владельцам.

Для существующей базы, созданной ранее через Hibernate, включён `baseline-on-migrate`:
Flyway помечает текущую схему версией 1 и применяет только новые миграции. Новые изменения схемы
добавляйте отдельными файлами `V3__...sql`, `V4__...sql` — не редактируйте уже применённые миграции.

## Структура проекта

```
src/main/java/io/dlrwee/trackfit/
  auth/           регистрация, вход, смена аккаунта
  security/       Spring Security, CSRF, remember-me, текущий пользователь
  user/           аккаунты
  exercise/       упражнения
  targetmuscle/   целевые мышцы
  workouttype/    типы тренировок
  workout/        тренировки
  workingset/     рабочие подходы
src/main/resources/
  static/         фронтенд (HTML/CSS/JS)
  db/migration/   миграции Flyway
src/test/java/    интеграционные тесты
```
