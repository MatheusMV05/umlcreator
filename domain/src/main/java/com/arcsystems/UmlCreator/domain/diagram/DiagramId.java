package com.arcsystems.UmlCreator.domain.diagram;

import java.util.Objects;
import java.util.UUID;

public record DiagramId(UUID value) {
    public DiagramId {
        Objects.requireNonNull(value, "DiagramId cannot be null");
    }

    public static DiagramId newId() {
        return new DiagramId(UUID.randomUUID());
    }

    public static DiagramId fromString(String raw) {
        return new DiagramId(UUID.fromString(raw));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}