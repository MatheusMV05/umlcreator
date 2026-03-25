package com.arcsystems.UmlCreator.domain.diagram;

import java.time.Instant;
import java.util.Objects;

public class Diagram {
    private final DiagramId id;
    private DiagramName name;
    private PlantUmlCode code;
    private DiagramType type;
    private final Instant createdAt;
    private Instant updatedAt;

    private Diagram(
            DiagramId id,
            DiagramName name,
            PlantUmlCode code,
            DiagramType type,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "Diagram id cannot be null");
        this.name = Objects.requireNonNull(name, "Diagram name cannot be null");
        this.code = Objects.requireNonNull(code, "Diagram code cannot be null");
        this.type = Objects.requireNonNull(type, "Diagram type cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated at cannot be null");
    }

    public static Diagram create(DiagramName name, PlantUmlCode code, DiagramType type) {
        Instant now = Instant.now();
        return new Diagram(DiagramId.newId(), name, code, type, now, now);
    }

    public static Diagram rehydrate(
            DiagramId id,
            DiagramName name,
            PlantUmlCode code,
            DiagramType type,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Diagram(id, name, code, type, createdAt, updatedAt);
    }

    public void updateCode(PlantUmlCode newCode) {
        this.code = Objects.requireNonNull(newCode, "New code cannot be null");
        this.updatedAt = Instant.now();
    }

    public void rename(DiagramName newName) {
        this.name = Objects.requireNonNull(newName, "New name cannot be null");
        this.updatedAt = Instant.now();
    }

    public DiagramId id() {
        return id;
    }

    public DiagramName name() {
        return name;
    }

    public PlantUmlCode code() {
        return code;
    }

    public DiagramType type() {
        return type;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
