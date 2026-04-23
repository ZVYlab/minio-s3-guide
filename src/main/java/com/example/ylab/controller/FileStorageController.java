package com.example.ylab.controller;

import com.example.ylab.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
public class FileStorageController {

    private final FileStorageService fileStorageService;

    /**
     * GET /api/v1/storage/{objectName} : Скачивание файла из хранилища.
     *
     * @param objectName Имя файла для скачивания.
     * @return ResponseEntity с содержимым файла.
     */
    @GetMapping("/{objectName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String objectName) {
        FileStorageService.DownloadedFile downloadedFile = fileStorageService.downloadFile(objectName);

        String encodedFilename = UriUtils.encode(downloadedFile.originalFilename(), StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType(downloadedFile.contentType()))
                .body(downloadedFile.content());
    }

    /**
     * POST /api/v1/storage/upload : Загрузка файла в хранилище.
     *
     * @param file Загружаемый файл.
     * @return ResponseEntity с именем загруженного файла (UUID.расширение).
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        String objectName = fileStorageService.uploadFile(file);
        return ResponseEntity.ok(objectName);
    }

    /**
     * DELETE /api/v1/storage/{objectName} : Удаление файла из хранилища.
     *
     * @param objectName Имя файла для удаления.
     * @return ResponseEntity со статусом 204 No Content.
     */
    @DeleteMapping("/{objectName}")
    public ResponseEntity<Void> deleteFile(@PathVariable String objectName) {
        fileStorageService.deleteFile(objectName);
        return ResponseEntity.noContent().build();
    }
}