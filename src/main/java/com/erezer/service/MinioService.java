package com.erezer.service;

import org.springframework.web.multipart.MultipartFile;

public interface MinioService {
    String upload(MultipartFile file, String bucket);

    void delete(String bucket, String objectName);
}
