package org.example.directoriesandfiles.scanner.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "directory_snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DirectorySnapshotEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "directory_path", nullable = false, unique = true, length = 2048)
    private String directoryPath;

    @Column(name = "directories_count", nullable = false)
    private Integer directoriesCount;

    @Column(name = "files_count", nullable = false)
    private Integer filesCount;

    @Column(name = "total_files_size", nullable = false)
    private Long totalFilesSize;

    @Builder.Default
    @OneToMany(
            mappedBy = "snapshot",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @OrderBy("sortOrder ASC")
    private List<SnapshotEntryEntity> entries = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public void addEntry(SnapshotEntryEntity entry) {
        entries.add(entry);
        entry.setSnapshot(this);
    }

    public void clearEntries() {
        for (SnapshotEntryEntity entry : entries) {
            entry.setSnapshot(null);
        }
        entries.clear();
    }
}
