package com.nomango.nomango.repository;

import com.nomango.nomango.entity.SavedPlace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedPlaceRepository extends JpaRepository<SavedPlace, Long> {
    void deleteByFolderIdAndPlaceId(Long folderId, Long placeId);
    boolean existsByFolderIdAndPlaceId(Long folderId, Long placeId);
    long countByFolderUserEmail(String email);
}
