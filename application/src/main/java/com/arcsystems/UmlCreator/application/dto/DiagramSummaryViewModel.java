package com.arcsystems.UmlCreator.application.dto;

import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import java.time.Instant;

public record DiagramSummaryViewModel(
        String id,
        String name,
        DiagramType type,
        Instant updatedAt
) {
}

