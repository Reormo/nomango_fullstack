package com.nomango.nomango.repository;

import com.nomango.nomango.entity.SavedPlace;
import com.nomango.nomango.entity.FolderSystemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SavedPlaceRepository extends JpaRepository<SavedPlace, Long> {
    void deleteByFolderIdAndPlaceId(Long folderId, Long placeId);
    boolean existsByFolderIdAndPlaceId(Long folderId, Long placeId);
    long countByFolderUserEmail(String email);

    @Modifying
    @Query(value = """
            INSERT INTO saved_place (folder_id, place_id, created_at)
            VALUES (:folderId, :placeId, UTC_TIMESTAMP(6))
            ON DUPLICATE KEY UPDATE id = id
            """, nativeQuery = true)
    int insertIfAbsent(@Param("folderId") Long folderId, @Param("placeId") Long placeId);

    @Query("""
            select distinct sp.place.id from SavedPlace sp
            where sp.folder.id = :folderId order by sp.place.id asc
            """)
    List<Long> findPlaceIdsByFolderId(@Param("folderId") Long folderId);

    @Query("""
            select count(distinct sp.folder.user.id) from SavedPlace sp
            where sp.folder.systemType = :systemType and sp.place.id = :placeId
            """)
    long countUniqueLikes(@Param("placeId") Long placeId,
                          @Param("systemType") FolderSystemType systemType);

    @Query("""
            select sp.place.id as placeId, count(distinct sp.folder.user.id) as itemCount
            from SavedPlace sp
            where sp.folder.systemType = :systemType and sp.place.id in :placeIds
            group by sp.place.id
            """)
    List<PlaceCountProjection> countUniqueLikesByPlaceIds(
            @Param("placeIds") List<Long> placeIds,
            @Param("systemType") FolderSystemType systemType);
}
