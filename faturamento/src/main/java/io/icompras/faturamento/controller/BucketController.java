package io.icompras.faturamento.controller;

import io.icompras.faturamento.config.props.bucket.BucketFile;
import io.icompras.faturamento.config.props.bucket.BucketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Objects;

@RestController
@RequestMapping("/bucket")
@RequiredArgsConstructor
public class BucketController {

    private final BucketService bucketService;

    @PostMapping
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {

            MediaType mediaType = MediaType.parseMediaType(Objects.requireNonNull(file.getContentType()));
            var bucketFile = new BucketFile(file.getOriginalFilename(), inputStream, mediaType, file.getSize());

            bucketService.upload(bucketFile);

            return ResponseEntity.ok("Arquivo enviado com sucesso");
        } catch (Exception exception) {
            return ResponseEntity.status(500).body("Erro ao enviar o arquivo: " + exception.getMessage());
        }

    }

    @GetMapping
    public ResponseEntity<String> getUrl(@RequestParam String fileName) {
        try {
            String url = bucketService.getUrl(fileName);
            return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY).body(url);

        } catch (Exception exception) {
            return ResponseEntity.status(500).body("Erro ao obter a URL do arquivo: " + exception.getMessage());
        }
    }
}
