package com.nomango.nomango.service;

import com.nomango.nomango.entity.FolderSystemType;
import com.nomango.nomango.repository.PlaceCountProjection;
import com.nomango.nomango.repository.ReviewRepository;
import com.nomango.nomango.repository.SavedPlaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceEngagementServiceTest {
    @Mock SavedPlaceRepository saved;
    @Mock ReviewRepository reviews;

    @Test
    void counts_are_based_on_server_projections_not_invented_and_missing_rows_are_zero() {
        var service = new PlaceEngagementService(saved, reviews);
        PlaceCountProjection firstLike = mock(PlaceCountProjection.class);
        when(firstLike.getPlaceId()).thenReturn(10L);
        when(firstLike.getItemCount()).thenReturn(2L);
        when(saved.countUniqueLikesByPlaceIds(List.of(10L, 20L), FolderSystemType.FAVORITES))
                .thenReturn(List.of(firstLike));
        when(reviews.countByPlaceIds(List.of(10L, 20L))).thenReturn(List.of());

        var counts = service.getCounts(List.of(10L, 20L, 10L));

        assertEquals(2, counts.size());
        assertEquals(2L, counts.get(0).likeCount());
        assertEquals(0L, counts.get(0).reviewCount());
        assertEquals(0L, counts.get(1).likeCount());
        assertEquals(0L, counts.get(1).reviewCount());
        assertNull(counts.get(0).averageRating());
        assertNull(counts.get(1).averageRating());
    }

    @Test
    void returned_average_uses_real_review_aggregate() {
        var service = new PlaceEngagementService(saved, reviews);
        com.nomango.nomango.repository.PlaceAverageRatingProjection row =
                mock(com.nomango.nomango.repository.PlaceAverageRatingProjection.class);
        when(row.getPlaceId()).thenReturn(10L);
        when(row.getAverageRating()).thenReturn(4.5);
        when(reviews.averageRatingsByPlaceIds(List.of(10L))).thenReturn(List.of(row));
        var data = service.getCounts(List.of(10L));
        assertEquals(4.5, data.get(0).averageRating());
        assertEquals(0L, data.get(0).reviewCount());
    }

    @Test
    void bad_or_oversized_queries_are_rejected_before_accessing_the_database() {
        var service = new PlaceEngagementService(saved, reviews);
        assertThrows(IllegalArgumentException.class, () -> service.getCounts(List.of()));
        assertThrows(IllegalArgumentException.class, () -> service.getCounts(List.of(0L)));
        assertThrows(IllegalArgumentException.class,
                () -> service.getCounts(java.util.Collections.nCopies(101, 1L)));
        verifyNoInteractions(saved, reviews);
    }
}
