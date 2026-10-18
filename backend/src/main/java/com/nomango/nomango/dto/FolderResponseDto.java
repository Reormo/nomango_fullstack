package com.nomango.nomango.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FolderResponseDto {
    private Long id;
    private String name;
    /** Null for normal folders, FAVORITES for the system folder. */
    private String systemType;

    public FolderResponseDto(Long id, String name) {
        this(id, name, null);
    }
}