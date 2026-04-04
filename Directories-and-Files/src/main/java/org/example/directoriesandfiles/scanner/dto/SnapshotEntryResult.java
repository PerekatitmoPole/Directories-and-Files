package org.example.directoriesandfiles.scanner.dto;

import lombok.Builder;
import org.example.directoriesandfiles.scanner.entity.EntryType;

@Builder
public record SnapshotEntryResult(
        String entryName,
        String fullPath,
        EntryType entryType,
        Long sizeBytes,
        Integer sortOrder
) {
}
