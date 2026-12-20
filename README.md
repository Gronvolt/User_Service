# Запуск проекта

## 1. Требования

Для запуска системы необходимы:

- Java 27
- Docker Desktop
- Docker Compose
- IntelliJ IDEA или другая IDE для запуска Spring Boot приложений

## 2. Запуск инфраструктуры

PostgreSQL и Kafka запускаются с помощью Docker Compose.

Файл `docker-compose.yml` находится в папке `User_Service`.

Откройте терминал в этой папке и выполните:

```bash
docker compose up -d
```

Будут запущены следующие компоненты:

| Компонент | Версия | Адрес |
|---|---|---|
| PostgreSQL | 17 | localhost:5432 |
| Kafka | 4.1.1 | localhost:9092 |

Параметры PostgreSQL:

- Database: `appdb`
- Username: `appuser`
- Password: задаётся в `docker-compose.yml`

Для проверки запущенных контейнеров:

```bash
docker compose ps
```

Данные PostgreSQL сохраняются в Docker volume `pgdata` и не удаляются при обычной остановке контейнеров.

## 3. Запуск Spring Boot приложений

После запуска PostgreSQL и Kafka необходимо запустить микросервисы.

Рекомендуемый порядок запуска:

1. **Config Server** — сервер централизованной конфигурации.
2. **Discovery Server** — сервер регистрации и обнаружения микросервисов (Eureka).
3. **User Service** — сервис управления пользователями.
4. **Notification Service** — сервис обработки Kafka-событий и отправки email-уведомлений.
5. **API Gateway** — единая точка входа для клиентских запросов.

Приложения запускаются отдельно из IDE или с помощью Maven.

## 4. Адреса сервисов

| Сервис | Порт | Адрес |
|---|---:|---|
| Config Server | 8888 | http://localhost:8888 |
| Discovery Server | 8761 | http://localhost:8761 |
| Notification Service | 8080 | http://localhost:8080 |
| User Service | 8081 | http://localhost:8081 |
| API Gateway | 8082 | http://localhost:8082 |

Панель Eureka доступна по адресу:

http://localhost:8761

После запуска сервисов `USER-SERVICE`, `NOTIFICATION-SERVICE` и `API-GATEWAY` должны появиться в списке зарегистрированных приложений со статусом `UP`.

## 5. Взаимодействие с API

Клиентские запросы к User Service выполняются через API Gateway.

Базовый адрес:

```text
http://localhost:8082/api/v1/users
```

Прямой доступ к User Service через порт 8081 также возможен, но для проверки маршрутизации следует использовать Gateway.

## 6. Остановка системы

Для остановки Spring Boot приложений завершите их работу в IDE.

Затем перейдите в папку `User_Service` и выполните:

```bash
docker compose down
```

Контейнеры PostgreSQL и Kafka будут остановлены.

Данные PostgreSQL в volume `pgdata` сохранятся.

Для удаления контейнеров вместе с данными PostgreSQL:

```bash
docker compose down -v
```

**Внимание:** команда `docker compose down -v` удаляет Docker volume с данными базы данных.