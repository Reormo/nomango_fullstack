package com.nomango.nomango.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Review photos only; objects live outside the application container and database. */
@Component
public class ReviewPhotoStorage {
    public record Uploaded(String key, String type) {}
    public static final int MAX_PHOTOS = 5;
    public static final long MAX_FILE_BYTES = 3L * 1024 * 1024;

    private final String bucket;
    private final String endpoint;
    private final String region;
    private final String publicBase;

    public ReviewPhotoStorage(@Value("${review.media.bucket:${REVIEW_MEDIA_BUCKET:}}") String bucket,
            @Value("${review.media.endpoint:${REVIEW_MEDIA_ENDPOINT:}}") String endpoint,
            @Value("${review.media.region:${REVIEW_MEDIA_REGION:auto}}") String region,
            @Value("${review.media.public-base:${REVIEW_MEDIA_PUBLIC_BASE_URL:}}") String publicBase) {
        this.bucket = bucket.trim();
        this.endpoint = endpoint.trim();
        this.region = region.trim();
        this.publicBase = publicBase.trim().replaceAll("/+$", "");
    }

    public void requireConfigured() {
        if (bucket.isBlank() || publicBase.isBlank() ||
                !publicBase.startsWith("https://") || (region.isBlank())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "리뷰 사진 저장소가 설정되지 않았습니다.");
        }
        if (!endpoint.isBlank() && !endpoint.startsWith("https://")) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "사진 저장소 HTTPS 설정을 확인해 주세요.");
        }
    }

    private S3Client createClient() {
        var builder = S3Client.builder().region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
        if (!endpoint.isBlank()) builder.endpointOverride(URI.create(endpoint));
        return builder.build();
    }

    public void validate(List<MultipartFile> photos) {
        if (photos == null || photos.isEmpty() || photos.size() > MAX_PHOTOS) {
            throw new IllegalArgumentException("사진은 1~5장 첨부해 주세요.");
        }
        for (MultipartFile photo : photos) {
            if (photo == null || photo.isEmpty() || photo.getSize() > MAX_FILE_BYTES) {
                throw new IllegalArgumentException("각 사진은 3MB 이하로 올려주세요.");
            }
            if (!List.of("image/jpeg", "image/png", "image/webp").contains(photo.getContentType())) {
                throw new IllegalArgumentException("JPEG, PNG, WebP 사진만 허용됩니다.");
            }
        }
    }

    private String verifiedType(byte[] bytes, String declared) {
        boolean jpeg = bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
        boolean png = bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G' && bytes[4] == 13 && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10;
        boolean webp = bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F' && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
        if ((jpeg && "image/jpeg".equals(declared)) || (png && "image/png".equals(declared)) ||
                (webp && "image/webp".equals(declared))) return declared;
        throw new IllegalArgumentException("사진 파일 형식을 확인해 주세요.");
    }

    public List<Uploaded> upload(List<MultipartFile> photos) {
        validate(photos);
        requireConfigured();
        List<Uploaded> uploaded = new ArrayList<>();
        try (S3Client client = createClient()) {
            try {
                for (MultipartFile photo : photos) {
                    byte[] bytes = photo.getBytes();
                    if (bytes.length == 0 || bytes.length > MAX_FILE_BYTES) {
                        throw new IllegalArgumentException("사진 크기가 허용 범위를 벗어났어요.");
                    }
                    String type = verifiedType(bytes, photo.getContentType());
                    String extension = "image/jpeg".equals(type) ? "jpg" : "image/png".equals(type) ? "png" : "webp";
                    String key = "review-photos/" + UUID.randomUUID() + "." + extension;
                    client.putObject(PutObjectRequest.builder().bucket(bucket).key(key)
                            .contentType(type).cacheControl("public, max-age=31536000, immutable")
                            .build(), RequestBody.fromBytes(bytes));
                    uploaded.add(new Uploaded(key, type));
                }
            } catch (Exception failure) {
                for (Uploaded photo : uploaded) {
                    try { client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(photo.key()).build()); }
                    catch (Exception ignored) { /* log/cleanup through bucket lifecycle monitoring */ }
                }
                throw failure;
            }
        } catch (IllegalArgumentException | ResponseStatusException error) {
            throw error;
        } catch (Exception error) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "사진 저장에 실패했습니다.", error);
        }
        return uploaded;
    }

    public void cleanup(List<Uploaded> photos) {
        if (photos.isEmpty()) return;
        try (S3Client client = createClient()) {
            for (Uploaded photo : photos) {
                try { client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(photo.key()).build()); }
                catch (Exception ignored) { /* cleanup best effort; monitor orphan objects */ }
            }
        } catch (Exception ignored) { /* cleanup best effort */ }
    }

    public String publicUrl(String key) {
        requireConfigured();
        if (key == null || !key.matches("review-photos/[0-9a-f-]{36}\\.(?:jpg|png|webp)")) {
            throw new IllegalArgumentException("올바르지 않은 사진 키입니다.");
        }
        return publicBase + "/" + key;
    }
}
