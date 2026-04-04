# Directories and Files

Веб-приложение на Spring Boot для сохранения snapshot локальной директории (при запуске - PostgreSQL).

После добавления пути сервер:
- валидирует директорию;
- считывает только первый уровень вложенности;
- сохраняет snapshot в базу данных;
- возвращает агрегированную информацию по директории и её содержимому.

## Возможности

- добавить snapshot директории;
- получить список сохранённых snapshot;
- посмотреть вложенные директории и файлы первого уровня;
- удалить snapshot;

## Запуск

Запуск из корня репозитория:

```powershell
cd Directories-and-Files 
docker compose up --build
```

По умолчанию приложение поднимается на:

```text
http://localhost:8080/
```

Если порт `8080` уже занят, можно переопределить его.

PowerShell:

```powershell
$env:APP_PORT = "8081" docker compose up --build
```

Время развёртывания ~ 4 минуты.

Тогда приложение будет доступно по адресу:

```text
http://localhost:8081/
```

## Web-интерфейс

После запуска откройте:

```text
http://localhost:8080/
```

Главная страница перенаправляет на:

```text
/client/index.html
```

В интерфейсе можно:

- ввести путь к директории;
- добавить snapshot в список;
- открыть содержимое snapshot кнопкой `Файлы`;
- удалить snapshot кнопкой `Удалить`.

Внутри контейнера проект монтируется как `/workspace`, поэтому для проверки удобно использовать, например:

```text
/workspace
```

или

```text
/workspace/src
```

## Параметры подключения к БД

- `host`: `localhost`
- `port`: `5432`
- `database`: `directories_files`
- `username`: `app`
- `password`: `app`

## Быстрая проверка через psql

Подключение к БД:

```powershell
docker compose exec db psql -U app -d directories_files
```

Полезные команды:

```sql
\dt
select * from directory_snapshots;
select * from snapshot_entries order by snapshot_id, sort_order;
```

## Пример работы:

![Фото](example.jpg)


## API

Базовый префикс API:

```text
/api/directories
```

### 1. Получить список snapshot

```http
GET /api/directories
```

Ответ `200 OK`:

```json
[
  {
    "id": "ffe91fee-3858-4311-8971-0cad0c210443",
    "createdAt": "2026-04-04T16:04:54.582048241Z",
    "directoryPath": "/workspace/src",
    "directoriesCount": 2,
    "filesCount": 0,
    "totalFilesSize": 0
  }
]
```

### 2. Создать snapshot

```http
POST /api/directories
Content-Type: application/json
```

Тело запроса:

```json
{
  "path": "/workspace/src"
}
```

Параметры запроса:

- `path` — строка, обязательное поле;
- путь должен существовать на стороне сервера;
- путь должен указывать именно на директорию.

Ответ `201 Created`:

```json
{
  "id": "ffe91fee-3858-4311-8971-0cad0c210443",
  "createdAt": "2026-04-04T16:04:54.582048241Z",
  "directoryPath": "/workspace/src",
  "directoriesCount": 2,
  "filesCount": 0,
  "totalFilesSize": 0
}
```

### 3. Получить содержимое snapshot

```http
GET /api/directories/{snapshotId}/entries
```

Параметры пути:

- `snapshotId` — `UUID` сохранённого snapshot.

Ответ `200 OK`:

```json
[
  {
    "entryName": "main",
    "fullPath": "/workspace/src/main",
    "entryType": "DIRECTORY",
    "sizeBytes": null,
    "sortOrder": 0
  },
  {
    "entryName": "test",
    "fullPath": "/workspace/src/test",
    "entryType": "DIRECTORY",
    "sizeBytes": null,
    "sortOrder": 1
  }
]
```

### 4. Удалить snapshot

```http
DELETE /api/directories/{snapshotId}
```

Параметры пути:

- `snapshotId` — `UUID` сохранённого snapshot.

Ответ:

```http
204 No Content
```

## Ошибки API

Формат ошибки:

```json
{
  "timestamp": "2026-04-04T16:07:43.282361772Z",
  "message": "Path must not be blank"
}
```

Основные сценарии:

- `400 Bad Request` — путь пустой или директория не существует;
- `404 Not Found` — snapshot не найден;
- `409 Conflict` — snapshot для этого пути уже существует;
- `500 Internal Server Error` — непредвиденная ошибка.