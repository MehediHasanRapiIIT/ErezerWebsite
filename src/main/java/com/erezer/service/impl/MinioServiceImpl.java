package com.erezer.service.impl;

import com.erezer.exception.BusinessRuleException;
import com.erezer.service.MinioService;
import io.minio.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class MinioServiceImpl implements MinioService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L; // 10 MB

    private final MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    public MinioServiceImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Override
    public String upload(MultipartFile file, String bucket) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessRuleException("File size exceeds 10MB limit");
        }
        try {
            ensureBucketExists(bucket);
            String objectName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            return endpoint + "/" + bucket + "/" + objectName;
        } catch (Exception e) {
            throw new BusinessRuleException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    public void delete(String bucket, String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            throw new BusinessRuleException("Failed to delete file: " + e.getMessage());
        }
    }

    private void ensureBucketExists(String bucket) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }
}
