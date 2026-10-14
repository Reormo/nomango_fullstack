package com.nomango.nomango.repository;

import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    List<Folder> findByUser(User user);
}