package com.nomango.nomango.controller;

import com.nomango.nomango.dto.FolderRequestDto;
import com.nomango.nomango.dto.FolderResponseDto;
import com.nomango.nomango.dto.PlaceResponseDto;
import com.nomango.nomango.service.FolderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
@RequiredArgsConstructor
public class FolderController {
    private final FolderService folderService;

    @PostMapping
    public ResponseEntity<String> create(
            @AuthenticationPrincipal String email,
            @RequestBody FolderRequestDto dto
    ) {
        folderService.createFolder(email, dto.getName());
        return ResponseEntity.ok("폴더 생성 완료");
    }

    @GetMapping
    public ResponseEntity<List<FolderResponseDto>> getMyFolders(
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(folderService.getMyFolders(email));
    }

    @PatchMapping("/{folderId}")
    public ResponseEntity<String> rename(
            @AuthenticationPrincipal String email,
            @PathVariable Long folderId,
            @RequestBody FolderRequestDto dto) {
        folderService.renameFolder(email, folderId, dto == null ? null : dto.getName());
        return ResponseEntity.ok("폴더 이름 변경 완료");
    }

    @PostMapping("/{folderId}/places/{placeId}")
    public ResponseEntity<String> savePlace(
            @AuthenticationPrincipal String email,
            @PathVariable Long folderId,
            @PathVariable Long placeId
    ) {
        folderService.savePlaceToFolder(email, folderId, placeId);
        return ResponseEntity.ok("장소 저장 완료");
    }

    @DeleteMapping("/{folderId}/places/{placeId}")
    public ResponseEntity<String> deletePlace(
            @AuthenticationPrincipal String email,
            @PathVariable Long folderId,
            @PathVariable Long placeId
    ) {
        folderService.deleteSavedPlace(email, folderId, placeId);
        return ResponseEntity.ok("장소 삭제 완료");
    }

    @DeleteMapping("/{folderId}")
    public ResponseEntity<String> deleteFolder(
            @AuthenticationPrincipal String email,
            @PathVariable Long folderId
    ) {
        folderService.deleteFolder(email, folderId);
        return ResponseEntity.ok("폴더 삭제 완료");
    }

    @GetMapping("/{folderId}/places")
    public ResponseEntity<List<PlaceResponseDto>> getPlaces(
            @AuthenticationPrincipal String email,
            @PathVariable Long folderId
    ) {
        return ResponseEntity.ok(folderService.getPlacesInFolder(email, folderId));
    }
}
