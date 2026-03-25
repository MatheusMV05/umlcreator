package com.arcsystems.UmlCreator.domain.diagram;
import java.time.Instant;

public class Diagram {
    private final DiagramId id;
    private DiagramName name;
    private DiagramType type;
    private PlantUmlCode Code;
    private final Instant criatedAt;
    private Instant alteredAt;

    public Diagram(DiagramId id, DiagramName name, DiagramType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.criatedAt = Instant.now();
        this.alteredAt = Instant.now();
    }
}
