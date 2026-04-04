package org.example.directoriesandfiles.gateway.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.directoriesandfiles.gateway.dto.CreateSnapshotRequest;
import org.example.directoriesandfiles.scanner.dto.SnapshotEntryResult;
import org.example.directoriesandfiles.scanner.dto.SnapshotResult;
import org.example.directoriesandfiles.scanner.service.SnapshotApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/directories")
@RequiredArgsConstructor
public class SnapshotController {

    private final SnapshotApplicationService snapshotApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SnapshotResult createSnapshot(@Valid @RequestBody CreateSnapshotRequest request) {
        return snapshotApplicationService.createSnapshot(request.path());
    }

    @GetMapping
    public List<SnapshotResult> getAllSnapshots() {
        return snapshotApplicationService.getAllSnapshots();
    }

    @GetMapping("/{snapshotId}/entries")
    public List<SnapshotEntryResult> getSnapshotEntries(@PathVariable UUID snapshotId) {
        return snapshotApplicationService.getSnapshotEntries(snapshotId);
    }

    @DeleteMapping("/{snapshotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSnapshot(@PathVariable UUID snapshotId) {
        snapshotApplicationService.deleteSnapshot(snapshotId);
    }
}
