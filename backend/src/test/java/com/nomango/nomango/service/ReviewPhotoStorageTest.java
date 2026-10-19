package com.nomango.nomango.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReviewPhotoStorageTest {
    private final ReviewPhotoStorage storage = new ReviewPhotoStorage("", "", "auto", "");

    @Test void rejects_unconfigured_storage_without_saving_anything() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, storage::requireConfigured);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
    }

    @Test void validates_photo_count_type_and_size() {
        var jpeg = new MockMultipartFile("photos", "a.jpg", "image/jpeg", new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff,0x01});
        assertDoesNotThrow(() -> storage.validate(List.of(jpeg)));
        assertThrows(IllegalArgumentException.class, () -> storage.validate(List.of()));
        assertThrows(IllegalArgumentException.class, () -> storage.validate(List.of(jpeg,jpeg,jpeg,jpeg,jpeg,jpeg)));
        var video = new MockMultipartFile("photos", "a.mp4", "video/mp4", new byte[]{1,2,3});
        assertThrows(IllegalArgumentException.class, () -> storage.validate(List.of(video)));
        var huge = new MockMultipartFile("photos", "huge.jpg", "image/jpeg", new byte[(int)ReviewPhotoStorage.MAX_FILE_BYTES+1]);
        assertThrows(IllegalArgumentException.class, () -> storage.validate(List.of(huge)));
    }
}
