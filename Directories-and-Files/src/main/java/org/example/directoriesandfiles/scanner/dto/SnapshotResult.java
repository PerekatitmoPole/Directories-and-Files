package org.example.directoriesandfiles.scanner.dto;

import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
public record SnapshotResult(
        UUID id,
        OffsetDateTime createdAt,
        String directoryPath,
        Integer directoriesCount,
        Integer filesCount,
        Long totalFilesSize
) { }
