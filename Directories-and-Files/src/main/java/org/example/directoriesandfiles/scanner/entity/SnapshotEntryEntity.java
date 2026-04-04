package org.example.directoriesandfiles.scanner.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "snapshot_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnapshotEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_name", nullable = false, length = 512)
    private String entryName;

    @Column(name = "full_path", nullable = false, length = 2048)
    private String fullPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 32)
    private EntryType entryType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "snapshot_id", nullable = false)
    private DirectorySnapshotEntity snapshot;
}
