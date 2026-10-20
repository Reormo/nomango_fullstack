package com.nomango.nomango.service;

import com.nomango.nomango.entity.Folder;
import com.nomango.nomango.entity.Place;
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
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import com.nomango.nomango.entity.FolderSystemType;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FolderServiceTest {

    @Mock
    private FolderRepository folderRepository;
    @Mock
    private SavedPlaceRepository savedPlaceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PlaceRepository placeRepository;

    private FolderService folderService;
    private User owner;
    private Folder folder;

    @BeforeEach
    void setUp() {
        folderService = new FolderService(
                folderRepository,
                savedPlaceRepository,
                userRepository,
                placeRepository
        );

        owner = User.builder()
                .email("owner@example.com")
                .password("encoded")
                .nickname("owner")
                .build();
        folder = new Folder("내 여행", owner);
    }

    @Test
    void 다른_사용자는_폴더에_장소를_저장할_수_없다() {
        when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));

        assertThrows(
                AccessDeniedException.class,
                () -> folderService.savePlaceToFolder("intruder@example.com", 1L, 10L)
        );

        verifyNoInteractions(placeRepository);
        verify(savedPlaceRepository, never()).save(any());
    }

    @Test
    void 이미_저장된_장소는_중복_저장하지_않는다() {
        Place place = new Place(
                "SEOUL",
                "테스트 장소",
                "NATURE",
                "테스트",
                "서울",
                37.5,
                127.0,
                null
        );

        when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(placeRepository.findById(10L)).thenReturn(Optional.of(place));
        folderService.savePlaceToFolder("owner@example.com", 1L, 10L);

        // The database handles the duplicate, without a racy exists()->save().
        verify(savedPlaceRepository).insertIfAbsent(1L, 10L);
        verify(savedPlaceRepository, never()).save(any());
    }

    @Test
    void creates_a_separate_system_folder_instead_of_reusing_same_named_normal_folder() {
        ReflectionTestUtils.setField(owner, "id", 8L);
        Folder ordinary = new Folder("좋아하는 장소", owner);
        Folder favorite = new Folder("좋아하는 장소", owner, FolderSystemType.FAVORITES);
        ReflectionTestUtils.setField(ordinary, "id", 1L);
        ReflectionTestUtils.setField(favorite, "id", 2L);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(folderRepository.findByUser(owner)).thenReturn(List.of(ordinary, favorite));

        var folders = folderService.getMyFolders("owner@example.com");

        verify(folderRepository).ensureFavoritesFolder(8L, "좋아하는 장소");
        assertEquals(null, folders.get(0).getSystemType());
        assertEquals("FAVORITES", folders.get(1).getSystemType());
    }

    @Test
    void user_can_delete_their_own_normal_folder_only() {
        when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
        folderService.deleteFolder("owner@example.com", 1L);
        verify(folderRepository).delete(folder);
    }

    @Test
    void another_user_cannot_delete_the_folder() {
        when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
        assertThrows(AccessDeniedException.class,
                () -> folderService.deleteFolder("stranger@example.com", 1L));
        verify(folderRepository, never()).delete(any());
    }

    @Test
    void system_favorites_folder_cannot_be_deleted() {
        Folder favorite = new Folder("좋아하는 장소", owner, FolderSystemType.FAVORITES);
        when(folderRepository.findById(1L)).thenReturn(Optional.of(favorite));
        assertThrows(IllegalArgumentException.class,
                () -> folderService.deleteFolder("owner@example.com", 1L));
        verify(folderRepository, never()).delete(any());
    }

    @Test
    void 빈_폴더_이름은_생성할_수_없다() {
        assertThrows(
                IllegalArgumentException.class,
                () -> folderService.createFolder("owner@example.com", "   ")
        );

        verifyNoInteractions(userRepository);
        verify(folderRepository, never()).save(any());
    }

    @Test
    void owner_can_rename_only_normal_folder() {
        when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
        folderService.renameFolder("owner@example.com", 1L, " 새 폴더 이름 ");
        assertEquals("새 폴더 이름", folder.getName());
        verify(folderRepository, never()).delete(any());
    }

    @Test
    void renamed_folder_is_protected_by_same_owner_and_system_rules_as_delete() {
        Folder favorite = new Folder("좋아하는 장소", owner, FolderSystemType.FAVORITES);
        when(folderRepository.findById(1L)).thenReturn(Optional.of(favorite));
        assertThrows(IllegalArgumentException.class,
                () -> folderService.renameFolder("owner@example.com", 1L, "변경"));
        assertEquals("좋아하는 장소", favorite.getName());
        assertThrows(AccessDeniedException.class,
                () -> folderService.renameFolder("intruder@example.com", 1L, "침입자"));
        assertThrows(IllegalArgumentException.class,
                () -> folderService.renameFolder("owner@example.com", 1L, " "));
    }

}
