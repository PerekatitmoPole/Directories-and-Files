package org.example.directoriesandfiles.scanner.service;

import lombok.RequiredArgsConstructor;
import org.example.directoriesandfiles.common.exception.DirectoryValidationException;
import org.example.directoriesandfiles.common.exception.SnapshotAlreadyExistsException;
import org.example.directoriesandfiles.common.exception.SnapshotNotFoundException;
import org.example.directoriesandfiles.scanner.dto.SnapshotEntryResult;
import org.example.directoriesandfiles.scanner.dto.SnapshotResult;
import org.example.directoriesandfiles.scanner.entity.DirectorySnapshotEntity;
import org.example.directoriesandfiles.scanner.entity.EntryType;
import org.example.directoriesandfiles.scanner.entity.SnapshotEntryEntity;
import org.example.directoriesandfiles.scanner.repository.DirectorySnapshotRepository;
import org.example.directoriesandfiles.scanner.repository.SnapshotEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SnapshotApplicationServiceImpl implements SnapshotApplicationService {

    private final DirectorySnapshotRepository snapshotRepository;
    private final SnapshotEntryRepository snapshotEntryRepository;
    private final NaturalSortService naturalSortService;

    @Override
    @Transactional
    public SnapshotResult createSnapshot(String path) {
        Path directoryPath = validateDirectoryPath(path);
        String normalizedPath = directoryPath.toString();

        if (snapshotRepository.existsByDirectoryPath(normalizedPath)) {
            throw new SnapshotAlreadyExistsException("Snapshot already exists for path: " + normalizedPath);
        }

        List<EntryCandidate> candidates = readFirstLevelEntries(directoryPath)
                .stream()
                .sorted(entryComparator())
                .toList();

        int directoriesCount = (int) candidates.stream()
                .filter(candidate -> candidate.entryType() == EntryType.DIRECTORY)
                .count();

        int filesCount = (int) candidates.stream()
                .filter(candidate -> candidate.entryType() == EntryType.FILE)
                .count();

        long totalFilesSize = candidates.stream()
                .filter(candidate -> candidate.entryType() == EntryType.FILE)
                .map(EntryCandidate::sizeBytes)
                .mapToLong(size -> size == null ? 0L : size)
                .sum();

        DirectorySnapshotEntity snapshot = DirectorySnapshotEntity.builder()
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .directoryPath(normalizedPath)
                .directoriesCount(directoriesCount)
                .filesCount(filesCount)
                .totalFilesSize(totalFilesSize)
                .build();

        for (int index = 0; index < candidates.size(); index++) {
            EntryCandidate candidate = candidates.get(index);
            snapshot.addEntry(SnapshotEntryEntity.builder()
                    .entryName(candidate.entryName())
                    .fullPath(candidate.fullPath())
                    .entryType(candidate.entryType())
                    .sizeBytes(candidate.sizeBytes())
                    .sortOrder(index)
                    .build());
        }

        DirectorySnapshotEntity saved = snapshotRepository.save(snapshot);
        return toSnapshotResult(saved);
    }

    @Override
    public List<SnapshotResult> getAllSnapshots() {
        return snapshotRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toSnapshotResult)
                .toList();
    }

    @Override
    public List<SnapshotEntryResult> getSnapshotEntries(UUID snapshotId) {
        snapshotRepository.findById(snapshotId)
                .orElseThrow(() -> new SnapshotNotFoundException("Snapshot not found: " + snapshotId));

        return snapshotEntryRepository.findAllBySnapshot_IdOrderBySortOrderAsc(snapshotId)
                .stream()
                .map(this::toSnapshotEntryResult)
                .toList();
    }

    @Override
    @Transactional
    public void deleteSnapshot(UUID snapshotId) {
        DirectorySnapshotEntity snapshot = snapshotRepository.findById(snapshotId)
                .orElseThrow(() -> new SnapshotNotFoundException("Snapshot not found: " + snapshotId));

        snapshotRepository.delete(snapshot);
    }

    private Path validateDirectoryPath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            throw new DirectoryValidationException("Path must not be blank");
        }

        try {
            Path path = Paths.get(rawPath.trim()).toRealPath();

            if (!Files.isDirectory(path)) {
                throw new DirectoryValidationException("Path is not a directory: " + rawPath);
            }

            if (!Files.isReadable(path)) {
                throw new DirectoryValidationException("Directory is not readable: " + rawPath);
            }

            return path;
        } catch (InvalidPathException exception) {
            throw new DirectoryValidationException("Invalid directory path: " + rawPath, exception);
        } catch (NoSuchFileException exception) {
            throw new DirectoryValidationException("Directory does not exist: " + rawPath, exception);
        } catch (IOException exception) {
            throw new DirectoryValidationException("Failed to access directory: " + rawPath, exception);
        }
    }

    private List<EntryCandidate> readFirstLevelEntries(Path directoryPath) {
        try (Stream<Path> stream = Files.list(directoryPath)) {
            return stream
                    .map(this::toEntryCandidate)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (IOException exception) {
            throw new DirectoryValidationException("Failed to read directory: " + directoryPath, exception);
        }
    }

    private EntryCandidate toEntryCandidate(Path path) {
        String entryName = path.getFileName() == null ? path.toString() : path.getFileName().toString();

        if (Files.isDirectory(path)) {
            return new EntryCandidate(
                    entryName,
                    path.toString(),
                    EntryType.DIRECTORY,
                    null
            );
        }

        if (Files.isRegularFile(path)) {
            try {
                return new EntryCandidate(
                        entryName,
                        path.toString(),
                        EntryType.FILE,
                        Files.size(path)
                );
            } catch (IOException exception) {
                throw new DirectoryValidationException("Failed to read file size: " + path, exception);
            }
        }

        return null;
    }

    private Comparator<EntryCandidate> entryComparator() {
        return Comparator
                .comparing((EntryCandidate candidate) -> candidate.entryType() == EntryType.DIRECTORY ? 0 : 1)
                .thenComparing(EntryCandidate::entryName, naturalSortService);
    }

    private SnapshotResult toSnapshotResult(DirectorySnapshotEntity entity) {
        return SnapshotResult.builder()
                .id(entity.getId())
                .createdAt(entity.getCreatedAt())
                .directoryPath(entity.getDirectoryPath())
                .directoriesCount(entity.getDirectoriesCount())
                .filesCount(entity.getFilesCount())
                .totalFilesSize(entity.getTotalFilesSize())
                .build();
    }

    private SnapshotEntryResult toSnapshotEntryResult(SnapshotEntryEntity entity) {
        return SnapshotEntryResult.builder()
                .entryName(entity.getEntryName())
                .fullPath(entity.getFullPath())
                .entryType(entity.getEntryType())
                .sizeBytes(entity.getSizeBytes())
                .sortOrder(entity.getSortOrder())
                .build();
    }

    private record EntryCandidate(
            String entryName,
            String fullPath,
            EntryType entryType,
            Long sizeBytes
    ) {
    }
}
