# TalentMind Mobile (MVP)

Мобильный клиент и сервис-прослойка (BFF) для платформы **TalentMind** — ИИ-сервиса по анализу телефонных интервью.

## 📖 О проекте
Задача системы — автоматизировать рутину рекрутера. Сразу после телефонного звонка запись разговора должна уйти на анализ в TalentMind, а через несколько минут вернуться в виде готового отчета по кандидату прямо на телефон.

Проект реализуется в рамках технического задания от ООО «Вебпрактик».

## 🛠 Технологический стек
Проект представляет собой монорепозиторий, разделенный на две основные части:

*   **Мобильное приложение (`/android`):** Kotlin, Jetpack Compose, Clean Architecture (MVVM), WorkManager (для отказоустойчивой очереди загрузки).
*   **Бэкенд-прослойка (`/backend`):** Python 3.13, FastAPI (асинхронный), SQLAlchemy, PostgreSQL, S3-совместимое хранилище (MinIO/Silo).
*   **Инфраструктура:** Docker, Docker Compose.

## 🚀 Как запустить бэкенд (локально)

### Предварительные требования
*   Docker Desktop.
*   Python 3.11+.

### Шаг 1: Запуск базы данных и S3
В папке `backend` выполните:
```bash
docker compose up -d
```
Шаг 2: Настройка окружения и запуск API
Активируйте виртуальное окружение и установите зависимости:

```bash
python -m venv venv
# Windows:
venv\Scripts\activate
pip install -r requirements.txt
```
Создайте файл .env (на основе .env.example).

Запустите сервер:

```bash
python -m uvicorn app.main:app --reload
```
Шаг 3: Проверка работы
Перейдите на  http://127.0.0.1:8000/docs

Быстрый тест загрузки файла:

В MinIO (http://localhost:9001, логин minioadmin) создайте бакет talentmind-recordings.

Добавьте тестового кандидата в БД:

```bash
docker exec -it backend-db-1 psql -U talentmind -d talentmind_db -c "INSERT INTO candidates (id, name, phone, vacancy_id) VALUES ('cand_1042', 'Иван Иванов', '+79991112233', 'sales-manager');"
```
В Swagger UI авторизуйтесь через кнопку Authorize (используйте recruiter@talentmind.ru / superpassword123).

Выполните POST /upload, передав cand_1042, sales-manager, true и любой медиафайл.

Примечание: так как реальный API-ключ TalentMind пока не выдан, запрос к их API вернет ошибку, но файл успешно сохранится в MinIO, а запись появится в БД со статусом failed.

## 📂 Структура проекта
```text
Mobile_TaleMind/
├── android/       # Исходный код мобильного приложения
├── backend/       # Исходный код сервера-прослойки (FastAPI)
├── docs/          # Документация проекта
│   ├── adr/       # Записи об архитектурных решениях
│   └── db/        # SQL-схемы базы данных
└── README.md      # Этот файл
```


