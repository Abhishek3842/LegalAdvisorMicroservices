package com.legaladvisor.pdfservice.storage;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;

@Service
public class AwsS3StorageService implements StorageService{
    private final S3Client client;

    @Value("${io.reflector.aws.s3.bucket-name}")
    private String bucket;

    public AwsS3StorageService(
            @Value("${spring.cloud.aws.credentials.access-key}") String accessKey,
            @Value("${spring.cloud.aws.credentials.secret-key}") String secretKey,
            @Value("${spring.cloud.aws.s3.region}") String region
    ) {
        this.client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey)
                        )
                )
                .build();
    }

    @Override
    public String upload(String bucket, String objectName, InputStream stream, long size, String contentType) throws Exception {
        if (bucket == null || bucket.isBlank()) bucket = this.bucket;

        client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(objectName)
                        .contentType(contentType)
                        .build(),
                RequestBody.fromInputStream(stream, size)
        );

        return "https://" + bucket + ".s3." + client.serviceClientConfiguration().region().id()
                + ".amazonaws.com/" + objectName;
    }

}
