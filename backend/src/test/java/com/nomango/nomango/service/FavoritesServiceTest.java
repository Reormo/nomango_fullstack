package com.nomango.nomango.service;

import com.nomango.nomango.dto.FavoriteStatusDto;
import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.FolderSystemType;
import com.nomango.nomango.entity.User;
import com.nomango.nomango.repository.FolderRepository;
import com.nomango.nomango.repository.PlaceRepository;
import com.nomango.nomango.repository.SavedPlaceRepository;
import com.nomango.nomango.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoritesServiceTest {
    @Mock FolderRepository folders;
    @Mock SavedPlaceRepository saved;
    @Mock PlaceRepository places;
    @Mock UserRepository users;

    FavoritesService service;
    User owner;
    Folder favoriteFolder;

    @BeforeEach
    void setUp() {
        service = new FavoritesService(folders, saved, places, users);
        owner = User.builder().email("owner@example.com").password("encoded").nickname("owner").build();
        ReflectionTestUtils.setField(owner, "id", 8L);
        favoriteFolder = new Folder("좋아하는 장소", owner, FolderSystemType.FAVORITES);
        ReflectionTestUtils.setField(favoriteFolder, "id", 3L);
    }

    private void exists() {
        when(users.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(folders.findByUserAndSystemType(owner, FolderSystemType.FAVORITES))
                .thenReturn(Optional.of(favoriteFolder));
    }

    @Test
    void liking_only_writes_to_the_system_folder() {
        exists();
        when(places.existsById(71L)).thenReturn(true);
        when(saved.countUniqueLikes(71L, FolderSystemType.FAVORITES)).thenReturn(4L);

        FavoriteStatusDto result = service.like("owner@example.com", 71L);

        assertTrue(result.liked());
        assertEquals(4L, result.likeCount());
        verify(folders).ensureFavoritesFolder(8L, "좋아하는 장소");
        verify(saved).insertIfAbsent(3L, 71L);
        verify(saved, never()).deleteByFolderIdAndPlaceId(anyLong(), anyLong());
    }

    @Test
    void unliking_only_deletes_the_system_folder_membership() {
        exists();
        when(places.existsById(71L)).thenReturn(true);

        FavoriteStatusDto result = service.unlike("owner@example.com", 71L);

        assertFalse(result.liked());
        verify(saved).deleteByFolderIdAndPlaceId(3L, 71L);
        verify(saved, never()).insertIfAbsent(anyLong(), anyLong());
    }

    @Test
    void a_nonexistent_place_is_never_saved_or_deleted() {
        assertThrows(IllegalArgumentException.class, () -> service.like("owner@example.com", -1L));
        assertThrows(IllegalArgumentException.class, () -> service.unlike("owner@example.com", 77L));
        verifyNoInteractions(saved, folders, users);
    }

    @Test
    void login_is_required_for_favorite_reads() {
        assertThrows(IllegalArgumentException.class, () -> service.getFavorites(null));
        verifyNoInteractions(saved, folders, users);
    }

    @Test
    void the_user_receives_only_their_own_system_folder_ids() {
        exists();
        when(saved.findPlaceIdsByFolderId(3L)).thenReturn(List.of(12L, 71L));
        var result = service.getFavorites("owner@example.com");
        assertEquals(3L, result.folderId());
        assertEquals(List.of(12L, 71L), result.placeIds());
    }
}
