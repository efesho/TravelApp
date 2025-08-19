# Система управления заявками на командировки

## Запуск локально (Docker Compose)
```bash
docker compose up --build
```

## API

Заголовки:
- `X-User-Id`: ID пользователя
- `X-User-Role`: `EMPLOYEE` или `MANAGER`

### Создать заявку (EMPLOYEE)
POST /api/trips  
Body:
```json
{
  "city": "Berlin",
  "startDate": "2025-09-01",
  "endDate": "2025-09-05",
  "reason": "Встречи с партнёрами"
}
```
Response 201:
```json
{"id": 1, "status": "PENDING", "...": "..."}
```

### Мои заявки (EMPLOYEE)
GET /api/trips/my

### Одобрить/Отклонить (MANAGER)
PATCH /api/trips/{id}/approve  
PATCH /api/trips/{id}/reject

## База данных
Скрипты схемы и начальных данных: `src/main/resources/schema.sql`, `data.sql`.

## Сборка
```bash
mvn -DskipTests package
```
