package com.nomango.nomango.service;

import com.nomango.nomango.dto.ReviewRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReviewPhotoTransactionGuardTest {
    @Test
    void review_and_photo_database_writes_share_a_transaction() throws Exception {
        var method = ReviewService.class.getDeclaredMethod(
                "addReviewWithPhotos", String.class, Long.class,
                ReviewRequestDto.class, List.class);
        Transactional tx = method.getAnnotation(Transactional.class);
        assertNotNull(tx, "Photo review writes must be transactional");
        assertFalse(tx.readOnly(), "Photo review writes must not be read-only");
    }
}
