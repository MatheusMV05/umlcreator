package com.arcsystems.UmlCreator.application.dto;

import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import java.time.Instant;

public record DiagramViewModel(
        String id,
        String name,
        String code,
        DiagramType type,
        Instant createdAt,
        Instant updatedAt
) {
}

