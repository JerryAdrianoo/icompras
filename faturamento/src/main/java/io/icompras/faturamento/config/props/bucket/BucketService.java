package io.icompras.faturamento.config.props.bucket;

import io.icompras.faturamento.config.props.MinioProps;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class BucketService {

    private final MinioClient client;
    private final MinioProps minioProps;

    public void upload(BucketFile bucketFile) {
        try {
            var object = PutObjectArgs.builder()
                    .bucket(minioProps.getBucketName())
                    .object(bucketFile.name())
                    .stream(bucketFile.inputStream(), bucketFile.size(), -1)
                    .contentType(bucketFile.mediaType().toString()) //application/pdf, json, image/jpeg
                    .build();

            client.putObject(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getUrl(String fileName) {
        try {
            var object = GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioProps.getBucketName())
                    .object(fileName)
                    .expiry(1, TimeUnit.HOURS)
                    .build();

            return client.getPresignedObjectUrl(object);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
