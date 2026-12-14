package com.research.document.storage;

import com.research.config.StorageProperties;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class B2StorageService implements StorageService{

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties storageProperties;

    @Override
    public void put(String key, InputStream data, long contentLength, String contentType) {
        byte[] bytes;
        try {
            bytes = data.readAllBytes();
        }catch (IOException ioe){
            throw new UncheckedIOException("failed to read data for" + key, ioe);
        }

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(storageProperties.bucket())
                        .key(key)
                        .contentType(contentType)
                        .contentLength(contentLength)
                        .build(),
                RequestBody.fromBytes(bytes)
        );

    }

    @Override
    public InputStream get(String key) {
        return s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(storageProperties.bucket())
                        .key(key)
                        .build()
        );
    }

    @Override
    public String getAsString(String key) {
        try (InputStream in = get(key)){
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            in.transferTo(out);
            return out.toString(StandardCharsets.UTF_8);

        }catch (IOException ioe){
            throw new UncheckedIOException("failed to read data for" + key, ioe);
        }
    }

    @Override
    public PresignedUrl presignGet(String key, Duration ttl) {
        return null;
    }

    @Override
    public void delete(String key) {

    }

    @Override
    public boolean exists(String key) {
        return false;
    }
}
