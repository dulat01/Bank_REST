# 🏦 Система Управления Банковскими Картами

Современная система управления банковскими картами, разработанная на Spring Boot с поддержкой JWT аутентификации, RESTful API и полной системой безопасности.

## 🚀 Особенности

- **Аутентификация и авторизация**: JWT-токены, роли USER и ADMIN
- **Управление картами**: CRUD операции, блокировка, активация
- **Переводы**: Безопасные переводы между своими картами
- **Безопасность**: Шифрование номеров карт, маскирование данных
- **API документация**: Swagger/OpenAPI интеграция
- **База данных**: PostgreSQL с Liquibase миграциями
- **Тестирование**: Юнит-тесты с MockMVC
- **Контейнеризация**: Docker Compose для быстрого развертывания

## 🛠 Технологии

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security 6** + JWT
- **Spring Data JPA**
- **PostgreSQL**
- **Liquibase**
- **Swagger/OpenAPI**
- **Docker & Docker Compose**
- **Maven**
- **JUnit 5** + Mockito

## 📋 Требования

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- PostgreSQL (или используйте Docker)

## ⚡ Быстрый старт

### 1. Клонирование репозитория
```bash
git clone https://github.com/your-repo/bank-cards.git
cd bank-cards
```

### 2. Запуск с Docker Compose
```bash
# Запуск базы данных и приложения
docker-compose up -d

# Проверка логов
docker-compose logs -f app
```

### 3. Доступ к приложению
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## 🔧 Локальная разработка

### Настройка базы данных
```bash
# Запуск только PostgreSQL
docker-compose up -d db

# Или установка PostgreSQL локально
# Создайте базу данных: bank_cards_db
# Пользователь: bank_user, пароль: bank_password
```

### Сборка и запуск
```bash
# Сборка проекта
mvn clean compile

# Запуск приложения
mvn spring-boot:run

# Или сборка JAR и запуск
mvn clean package
java -jar target/bank-cards-1.0.0.jar
```

## 🔐 Аутентификация

### Тестовые пользователи
После запуска доступны следующие пользователи:

| Роль | Username | Email | Пароль |
|------|----------|--------|---------|
| ADMIN | admin | admin@example.com | password |
| USER | user | user@example.com | password |
| USER | testuser | testuser@example.com | password |

### Получение JWT токена
```bash
curl -X POST http://localhost:8080/api/auth/login \\
  -H "Content-Type: application/json" \\
  -d '{
    "username": "user",
    "password": "password"
  }'
```

### Использование токена
```bash
curl -X GET http://localhost:8080/api/cards \\
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📡 API Endpoints

### Аутентификация
- `POST /api/auth/login` - Вход в систему
- `POST /api/auth/register` - Регистрация пользователя
- `GET /api/auth/me` - Информация о текущем пользователе

### Карты
- `POST /api/cards` - Создание карты
- `GET /api/cards` - Список карт пользователя
- `GET /api/cards/{id}` - Информация о карте
- `PUT /api/cards/{id}` - Обновление карты
- `POST /api/cards/{id}/block` - Блокировка карты

### Переводы
- `POST /api/transfers` - Создание перевода
- `GET /api/transfers` - История переводов
- `GET /api/transfers/cards/{id}` - Переводы по карте
- `GET /api/transfers/{id}` - Информация о переводе

### Администрирование
- `GET /api/admin/cards` - Все карты в системе
- `POST /api/admin/cards/{id}/activate` - Активация карты
- `POST /api/admin/cards/{id}/block` - Блокировка карты
- `DELETE /api/admin/cards/{id}` - Удаление карты

## 🏗 Архитектура

```
src/
├── main/java/com/example/bankcards/
│   ├── config/          # Конфигурация Spring Security, OpenAPI
│   ├── controller/      # REST контроллеры
│   ├── dto/            # Data Transfer Objects
│   ├── entity/         # JPA сущности
│   ├── exception/      # Кастомные исключения и обработчики
│   ├── repository/     # Spring Data JPA репозитории
│   ├── security/       # JWT утилиты и фильтры
│   ├── service/        # Бизнес-логика
│   └── util/           # Утилиты (шифрование карт)
├── main/resources/
│   ├── db/changelog/   # Liquibase миграции
│   ├── application.yml # Конфигурация приложения
│   └── application-docker.yml # Docker конфигурация
└── test/java/          # Юнит-тесты
```

## 🔒 Безопасность

### Шифрование данных
- Номера карт шифруются с помощью AES перед сохранением
- Отображаются только маскированные номера (**** **** **** 1234)
- Пароли хэшируются с помощью BCrypt

### Авторизация
- **USER**: Может управлять только своими картами
- **ADMIN**: Полный доступ ко всем операциям

### JWT Токены
- Время жизни: 24 часа
- Содержат роль пользователя и ID
- Автоматическое обновление не реализовано (по требованиям безопасности)

## 🧪 Тестирование

### Запуск тестов
```bash
# Все тесты
mvn test

# Конкретный тест
mvn test -Dtest=AuthServiceTest

# Генерация отчета о покрытии
mvn jacoco:report
```

### Тестирование API
Используйте Swagger UI по адресу http://localhost:8080/swagger-ui.html или любой HTTP клиент (Postman, curl).

## 🐳 Docker

### Docker Compose
```yaml
# Полная среда разработки
docker-compose up -d

# Только база данных
docker-compose up -d db

# Перестроение образов
docker-compose up --build
```

### Переменные окружения
```bash
# База данных
DB_HOST=localhost
DB_PORT=5432
DB_NAME=bank_cards_db
DB_USERNAME=bank_user
DB_PASSWORD=bank_password

# JWT
JWT_SECRET=mySecretKey123456789012345678901234567890
JWT_EXPIRATION=86400000

# Шифрование
ENCRYPTION_KEY=MySecretKey12345
```

## 📊 Мониторинг

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Логирование
Логи доступны в контейнере:
```bash
docker-compose logs -f app
```

## 🚀 Деплой в Production

### Переменные окружения для продакшена
```bash
SPRING_PROFILES_ACTIVE=production
DB_HOST=your-db-host
DB_PASSWORD=secure-password
JWT_SECRET=your-256-bit-secret
ENCRYPTION_KEY=your-encryption-key
```

### Рекомендации
- Используйте внешнюю базу данных (AWS RDS, Google Cloud SQL)
- Настройте HTTPS
- Используйте внешний secret manager для ключей
- Настройте мониторинг и логирование
- Регулярно обновляйте зависимости

## 🤝 Разработка

### Добавление новых функций
1. Создайте ветку от `main`
2. Добавьте тесты для новой функциональности
3. Реализуйте функцию
4. Обновите документацию
5. Создайте Pull Request

### Стиль кода
- Следуйте Java Code Conventions
- Используйте Lombok для уменьшения boilerplate кода
- Документируйте API с помощью OpenAPI аннотаций
- Покрытие тестами должно быть >80%

## 📝 Лицензия

MIT License. См. [LICENSE](LICENSE) для подробностей.

## 👥 Команда разработки

- Backend Developer: [Ваше имя]
- Email: support@bankcards.com
- GitHub: https://github.com/your-repo/bank-cards

---

**⚠️ Важно**: Это демонстрационный проект. Для использования в продакшене требуется дополнительная настройка безопасности и тестирование.