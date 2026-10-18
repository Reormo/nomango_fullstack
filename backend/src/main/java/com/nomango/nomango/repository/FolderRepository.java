package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.entity.FolderSystemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    List<Folder> findByUser(User user);

    Optional<Folder> findByUserAndSystemType(User user, FolderSystemType systemType);

    // MySQL 8: uk_folder_user_system_type guarantees exactly one FAVORITES folder per user.
    // Never convert an ordinary folder based on its display name.
    @Modifying
    @Query(value = """
            INSERT INTO folder (name, user_id, system_type)
            VALUES (:name, :userId, 'FAVORITES')
            ON DUPLICATE KEY UPDATE id = id
            """, nativeQuery = true)
    int ensureFavoritesFolder(@Param("userId") Long userId, @Param("name") String name);
}