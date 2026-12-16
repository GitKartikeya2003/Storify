package com.example.Drive_Service.dtos;

import java.util.UUID;

public record FolderRequest(
        String name, UUID parentId
) {
}
