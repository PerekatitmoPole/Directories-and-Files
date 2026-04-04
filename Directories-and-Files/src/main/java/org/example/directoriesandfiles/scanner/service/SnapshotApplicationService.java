package org.example.directoriesandfiles.scanner.service;

import org.example.directoriesandfiles.scanner.dto.SnapshotEntryResult;
import org.example.directoriesandfiles.scanner.dto.SnapshotResult;

import java.util.List;
import java.util.UUID;

public interface SnapshotApplicationService {

    SnapshotResult createSnapshot(String path);

    List<SnapshotResult> getAllSnapshots();

    List<SnapshotEntryResult> getSnapshotEntries(UUID snapshotId);

    void deleteSnapshot(UUID snapshotId);
}
