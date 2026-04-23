package com.example.ylab.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "minio")
public record MinioProperties(
        @NotBlank String bucket
)  {

    @Override
    public String toString() {
        return "MinioProperties[bucket=" + bucket + "]";
    }
}