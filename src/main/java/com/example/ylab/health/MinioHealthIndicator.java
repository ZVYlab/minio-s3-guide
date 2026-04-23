package com.example.ylab.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import com.example.ylab.config.MinioProperties;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

/**
 * Health Indicator для проверки состояния подключения к MinIO.
 * Проверяет, что сервер MinIO доступен и основной бакет существует.
 */
@Component("minio")
@RequiredArgsConstructor
public class MinioHealthIndicator implements HealthIndicator {

    private final S3Client s3Client;
    private final MinioProperties minioProperties;

    @Override
    public Health health() {
        String bucketName = minioProperties.bucket();
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            return Health.up()
                    .withDetail("bucketName", bucketName)
                    .withDetail("message", "Подключение к MinIO в порядке, бакет существует.")
                    .build();
        } catch (NoSuchBucketException e) {
            return Health.down()
                    .withDetail("bucketName", bucketName)
                    .withDetail("error", String.format("Бакет '%s' не найден.", bucketName))
                    .build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("error", "Не удалось подключиться к MinIO: " + e.getMessage())
                    .build();
        }
    }
}