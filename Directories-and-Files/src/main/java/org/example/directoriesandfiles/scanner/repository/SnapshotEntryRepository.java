package org.example.directoriesandfiles.scanner.repository;

import org.example.directoriesandfiles.scanner.entity.SnapshotEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SnapshotEntryRepository extends JpaRepository<SnapshotEntryEntity, Long> {
    List<SnapshotEntryEntity> findAllBySnapshot_IdOrderBySortOrderAsc(UUID snapshotId);
}
