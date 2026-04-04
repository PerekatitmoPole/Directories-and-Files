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