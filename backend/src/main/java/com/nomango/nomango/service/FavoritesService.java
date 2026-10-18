package com.nomango.nomango.service;

import com.nomango.nomango.dto.FavoriteStatusDto;
import com.nomango.nomango.dto.FavoritesResponseDto;
import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.FolderSystemType;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.FolderRepository;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.SavedPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoritesService {
    private static final String DEFAULT_NAME = "좋아하는 장소";

    private final FolderRepository folderRepository;
    private final SavedPlaceRepository savedPlaceRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;

    public FavoritesResponseDto getFavorites(String email) {
        Folder folder = ensureOwnedFavoritesFolder(email);
        return new FavoritesResponseDto(folder.getId(),
                savedPlaceRepository.findPlaceIdsByFolderId(folder.getId()));
    }

    public FavoriteStatusDto like(String email, Long placeId) {
        requireExistingPlace(placeId);
        Folder folder = ensureOwnedFavoritesFolder(email);
        savedPlaceRepository.insertIfAbsent(folder.getId(), placeId);
        return status(placeId, true);
    }

    public FavoriteStatusDto unlike(String email, Long placeId) {
        requireExistingPlace(placeId);
        Folder folder = ensureOwnedFavoritesFolder(email);
        // Removing a like must NEVER remove membership from any other folder.
        // A repeat DELETE is successful even if no row remains.
        savedPlaceRepository.deleteByFolderIdAndPlaceId(folder.getId(), placeId);
        return status(placeId, false);
    }

    private Folder ensureOwnedFavoritesFolder(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("로그인이 필요합니다.");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));
        folderRepository.ensureFavoritesFolder(user.getId(), DEFAULT_NAME);
        return folderRepository.findByUserAndSystemType(user, FolderSystemType.FAVORITES)
                .orElseThrow(() -> new IllegalStateException("기본 좋아요 폴더를 확인할 수 없습니다."));
    }

    private void requireExistingPlace(Long placeId) {
        if (placeId == null || placeId <= 0 || !placeRepository.existsById(placeId)) {
            throw new IllegalArgumentException("장소를 찾을 수 없습니다.");
        }
    }

    private FavoriteStatusDto status(Long placeId, boolean liked) {
        return new FavoriteStatusDto(placeId, liked,
                savedPlaceRepository.countUniqueLikes(placeId, FolderSystemType.FAVORITES));
    }
}
