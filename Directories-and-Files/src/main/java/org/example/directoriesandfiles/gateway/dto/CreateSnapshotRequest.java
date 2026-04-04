package org.example.directoriesandfiles.gateway.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSnapshotRequest(
        @NotBlank(message = "Path must not be blank")
        String path
) {
}
