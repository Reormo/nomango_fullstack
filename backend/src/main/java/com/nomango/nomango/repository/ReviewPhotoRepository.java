package com.nomango.nomango.repository;

import com.nomango.nomango.entity.ReviewPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewPhotoRepository extends JpaRepository<ReviewPhoto, Long> {
    List<ReviewPhoto> findByReviewIdInOrderByReviewIdAscDisplayOrderAsc(List<Long> reviewIds);
}
