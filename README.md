# MinIO File Storage Service

Этот проект представляет собой сервис для хранения файлов, построенный на Spring Boot и использующий MinIO в качестве S3-совместимого хранилища.

## Особенности

- **Загрузка файлов**: Загрузка файлов в хранилище MinIO.
- **Скачивание файлов**: Скачивание файлов из хранилища по их уникальному имени.
- **Удаление файлов**: Удаление файлов из хранилища.
- **Проверка состояния**: Эндпоинт Actuator для проверки состояния подключения к MinIO.

## Технологический стек

- **Java 21**
- **Spring Boot 3.2.5**
- **Maven**
- **Docker**
- **MinIO**
- **Spring Cloud AWS S3**

## Быстрый старт

### Требования

- **Java 21** или выше
- **Docker** и **Docker Compose**

### Запуск

1.  **Запустите MinIO:**
    В корневой директории проекта выполните команду:
    ```bash
    docker-compose up -d
    ```
    Это запустит контейнер MinIO. Вы можете получить доступ к консоли MinIO по адресу [http://localhost:9011](http://localhost:9011) с учетными данными `admin` / `admin123`.

2.  **Запустите приложение:**
    Вы можете запустить приложение одним из следующих способов:

    *   **Через Maven:**
        ```bash
        ./mvnw spring-boot:run
        ```
    *   **Через вашу IDE:**
        Запустите главный класс `MinioApplication`.

    Приложение будет доступно по адресу [http://localhost:8090](http://localhost:8090).

## Структура проекта

-   `src/main/java`: Исходный код приложения.
    -   `config`: Конфигурационные классы, например, для свойств MinIO.
    -   `controller`: REST-контроллеры для обработки HTTP-запросов.
    -   `service`: Бизнес-логика приложения.
    -   `health`: Индикаторы состояния для Spring Boot Actuator.
-   `src/main/resources`: Ресурсы приложения.
    -   `application.yaml`: Основной конфигурационный файл.
-   `docker-compose.yml`: Файл для запуска MinIO с помощью Docker Compose.
-   `pom.xml`: Файл с зависимостями и конфигурацией сборки Maven.

## API Эндпоинты

Все эндпоинты доступны по базовому пути `/api/v1/storage`.

-   **Загрузка файла:**
    -   **Метод**: `POST`
    -   **URL**: `/upload`
    -   **Тело запроса**: `multipart/form-data` с ключом `file`.
    -   **Пример с curl:**
        ```bash
        curl -X POST -F "file=@/path/to/your/file.txt" http://localhost:8090/api/v1/storage/upload
        ```

-   **Скачивание файла:**
    -   **Метод**: `GET`
    -   **URL**: `/{objectName}`
    -   **Пример с curl:**
        ```bash
        curl -o downloaded_file.txt http://localhost:8090/api/v1/storage/{objectName}
        ```

-   **Удаление файла:**
    -   **Метод**: `DELETE`
    -   **URL**: `/{objectName}`
    -   **Пример с curl:**
        ```bash
        curl -X DELETE http://localhost:8090/api/v1/storage/{objectName}
        ```

## Конфигурация

Основные параметры конфигурации находятся в файле `src/main/resources/application.yaml`. Вы можете переопределить их с помощью переменных окружения:

-   `MINIO_ENDPOINT`: URL эндпоинта MinIO (по умолчанию: `http://localhost:9010`).
-   `MINIO_ACCESS_KEY`: Ключ доступа MinIO (по умолчанию: `admin`).
-   `MINIO_SECRET_KEY`: Секретный ключ MinIO (по умолчанию: `admin123`).
-   `MINIO_BUCKET_NAME`: Имя бакета (по умолчанию: `demobucket`).