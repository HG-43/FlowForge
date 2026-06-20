package com.flowforge.service;

import com.flowforge.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    @Value("${flowforge.upload.dir}")
    private String uploadDir;

    @Value("${flowforge.upload.storage-type:local}")
    private String storageType;

    @Value("${flowforge.aws.bucket:}")
    private String s3Bucket;

    @Value("${flowforge.aws.region:us-east-1}")
    private String awsRegion;

    @Value("${flowforge.aws.access-key:}")
    private String awsAccessKey;

    @Value("${flowforge.aws.secret-key:}")
    private String awsSecretKey;

    public String store(MultipartFile file) {
        validateFile(file);
        String fileName = UUID.randomUUID() + "_" + sanitize(file.getOriginalFilename());

        if ("s3".equalsIgnoreCase(storageType) && !s3Bucket.isBlank()) {
            return storeToS3(file, fileName);
        }
        return storeLocally(file, fileName);
    }

    private String storeLocally(MultipartFile file, String fileName) {
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/api/uploads/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    private String storeToS3(MultipartFile file, String fileName) {
        try (S3Client s3 = buildS3Client()) {
            s3.putObject(
                    PutObjectRequest.builder().bucket(s3Bucket).key(fileName).contentType(file.getContentType()).build(),
                    RequestBody.fromBytes(file.getBytes())
            );
            return String.format("https://%s.s3.%s.amazonaws.com/%s", s3Bucket, awsRegion, fileName);
        } catch (IOException e) {
            throw new BadRequestException("Failed to upload to S3: " + e.getMessage());
        }
    }

    private S3Client buildS3Client() {
        return S3Client.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(awsAccessKey, awsSecretKey)))
                .build();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BadRequestException("File exceeds 10MB limit");
        }
    }

    private String sanitize(String name) {
        if (name == null) return "file";
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
