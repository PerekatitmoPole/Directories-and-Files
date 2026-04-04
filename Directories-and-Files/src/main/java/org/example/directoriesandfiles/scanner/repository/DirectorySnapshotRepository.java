package org.example.directoriesandfiles.scanner.repository;

import org.example.directoriesandfiles.scanner.entity.DirectorySnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DirectorySnapshotRepository extends JpaRepository<DirectorySnapshotEntity, UUID> {

    boolean existsByDirectoryPath(String directoryPath);

    List<DirectorySnapshotEntity> findAllByOrderByCreatedAtDesc();
}
