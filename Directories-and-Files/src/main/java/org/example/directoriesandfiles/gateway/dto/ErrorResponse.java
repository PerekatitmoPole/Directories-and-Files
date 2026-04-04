package org.example.directoriesandfiles.gateway.dto;

import java.time.OffsetDateTime;

public record ErrorResponse(
        OffsetDateTime timestamp,
        String message
) { }
