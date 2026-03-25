package com.arcsystems.UmlCreator.domain.diagram;
import java.util.Objects;
import java.util.UUID;

public record DiagramId(UUID id) {
    public DiagramId {
        Objects.requireNonNull(id, "DiagramId cannot be null");
    }
}