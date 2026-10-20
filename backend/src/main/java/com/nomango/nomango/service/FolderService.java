package com.nomango.nomango.service;

import com.nomango.nomango.dto.FolderResponseDto;
import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.FolderSystemType;
import com.nomango.nomango.entity.Place;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.FolderRepository;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.SavedPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FolderService {
    private final FolderRepository folderRepository;
    private final SavedPlaceRepository savedPlaceRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;

    public void createFolder(String email, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("폴더 이름을 입력해주세요.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));
        folderRepository.save(new Folder(name.trim(), user));
    }

    public void renameFolder(String email, Long folderId, String proposedName) {
        Folder folder = getOwnedFolder(folderId, email);
        if (folder.getSystemType() != null) {
            throw new IllegalArgumentException("기본 좋아하는 장소 폴더의 이름은 변경할 수 없습니다.");
        }
        if (proposedName == null || proposedName.isBlank() || proposedName.trim().length() > 255) {
            throw new IllegalArgumentException("폴더 이름은 1~255자로 입력해 주세요.");
        }
        folder.rename(proposedName.trim());
    }

    public void savePlaceToFolder(String email, Long folderId, Long placeId) {
        getOwnedFolder(folderId, email);
        placeRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("장소를 찾을 수 없습니다."));
        // Atomic upsert also handles simultaneous favorite and folder-picker saves.
        savedPlaceRepository.insertIfAbsent(folderId, placeId);
    }

    public void deleteFolder(String email, Long folderId) {
        Folder folder = getOwnedFolder(folderId, email);
        if (folder.getSystemType() != null) {
            throw new IllegalArgumentException("기본 좋아요 폴더는 삭제할 수 없습니다.");
        }
        // Folder.savedPlaces is cascade=ALL. Removing one user-owned folder
        // removes its membership rows only, never the shared Place records.
        folderRepository.delete(folder);
    }

    public void deleteSavedPlace(String email, Long folderId, Long placeId) {
        getOwnedFolder(folderId, email);

        if (!savedPlaceRepository.existsByFolderIdAndPlaceId(folderId, placeId)) {
            throw new IllegalArgumentException("폴더에 저장되지 않은 장소입니다.");
        }

        savedPlaceRepository.deleteByFolderIdAndPlaceId(folderId, placeId);
    }

    @Transactional(readOnly = true)
    public List<PlaceResponseDto> getPlacesInFolder(String email, Long folderId) {
        return getOwnedFolder(folderId, email).getSavedPlaces().stream()
                .map(sp -> PlaceResponseDto.fromEntity(sp.getPlace()))
                .collect(Collectors.toList());
    }

    // The default folder is provisioned lazily for existing and newly registered users.
    // This GET path writes once per user (using an atomic DB upsert).
    public List<FolderResponseDto> getMyFolders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));
        folderRepository.ensureFavoritesFolder(user.getId(), "좋아하는 장소");
        return folderRepository.findByUser(user).stream()
                .map(f -> new FolderResponseDto(f.getId(), f.getName(),
                        f.getSystemType() == FolderSystemType.FAVORITES ? "FAVORITES" : null))
                .collect(Collectors.toList());
    }

    private Folder getOwnedFolder(Long folderId, String email) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("폴더를 찾을 수 없습니다."));

        if (email == null || folder.getUser() == null || !folder.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("해당 폴더에 대한 접근 권한이 없습니다.");
        }

        return folder;
    }
}
