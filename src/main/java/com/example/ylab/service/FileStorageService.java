package com.example.ylab.service;

import com.example.ylab.config.MinioProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageService {

    private final S3Client s3Client;
    private final MinioProperties properties;

    /**
     * DTO для передачи данных скачанного файла.
     * @param originalFilename Оригинальное имя файла.
     * @param contentType      MIME-тип файла.
     * @param content          Содержимое файла в виде массива байт.
     */
    public record DownloadedFile(
            String originalFilename,
            String contentType,
            byte[] content
    ) {}

    /**
     * Загружает файл в MinIO, сохраняя оригинальное имя в метаданных,
     * и возвращает его уникальное имя (включая расширение).
     *
     * @param file Загружаемый файл.
     * @return Сгенерированное уникальное имя файла.
     */
    public String uploadFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                log.error("Попытка загрузить пустой файл.");
                throw new RuntimeException("Файл не может быть пустым.");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String objectName = UUID.randomUUID().toString() + extension;
            log.info("Загрузка файла '{}'. Новое имя: {}", originalFilename, objectName);

            Map<String, String> metadata = new HashMap<>();
            metadata.put("original-filename", URLEncoder.encode(originalFilename, StandardCharsets.UTF_8));

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(objectName)
                    .contentType(file.getContentType())
                    .metadata(metadata)
                    .build();

            s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
            log.info("Файл '{}' успешно загружен.", objectName);
            return objectName;
        } catch (IOException e) {
            log.error("Ошибка при чтении файла для загрузки: {}", e.getMessage());
            throw new RuntimeException("Ошибка при обработке файла.", e);
        } catch (Exception e) {
            log.error("Не удалось загрузить файл: {}", e.getMessage());
            throw new RuntimeException("Ошибка при загрузке файла.", e);
        }
    }

    /**
     * Скачивает файл из MinIO.
     *
     * @param objectName Уникальное имя файла в хранилище.
     * @return DTO с содержимым файла и его метаданными.
     */
    public DownloadedFile downloadFile(String objectName) {
        try {
            // 1. Получаем метаданные объекта, чтобы извлечь оригинальное имя
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(objectName)
                    .build();
            HeadObjectResponse headResponse = s3Client.headObject(headRequest);
            // Декодируем имя файла из метаданных
            String originalFilename = URLDecoder.decode(headResponse.metadata().get("original-filename"), StandardCharsets.UTF_8);
            String contentType = headResponse.contentType();

            // 2. Получаем сам объект (его содержимое)
            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(objectName)
                    .build();
            ResponseBytes<GetObjectResponse> responseBytes = s3Client.getObjectAsBytes(getRequest);

            log.info("Файл '{}' (оригинальное имя: '{}') успешно скачан.", objectName, originalFilename);
            return new DownloadedFile(originalFilename, contentType, responseBytes.asByteArray());

        } catch (Exception e) {
            log.error("Ошибка при скачивании файла '{}': {}", objectName, e.getMessage());
            throw new RuntimeException("Ошибка при скачивании файла.", e);
        }
    }

    /**
     * Удаляет файл из MinIO по его имени.
     *
     * @param objectName Имя файла для удаления.
     */
    public void deleteFile(String objectName) {
        try {
            log.info("Запрос на удаление файла: {}", objectName);
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(objectName)
                    .build();

            s3Client.deleteObject(request);
            log.info("Файл '{}' успешно удален.", objectName);
        } catch (Exception e) {
            log.error("Ошибка при удалении файла '{}': {}", objectName, e.getMessage());
            throw new RuntimeException("Ошибка при удалении файла.", e);
        }
    }
}