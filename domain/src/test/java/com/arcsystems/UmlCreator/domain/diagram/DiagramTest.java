package com.arcsystems.UmlCreator.domain.diagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiagramTest {

    @Test
    void shouldCreateAndMutateDiagram() {
        Diagram diagram = Diagram.create(
                new DiagramName("Core Diagram"),
                new PlantUmlCode("@startuml\nclass A\n@end"),
                DiagramType.CLASS
        );

        assertNotNull(diagram.id());
        assertEquals("Core Diagram", diagram.name().value());
        assertEquals(DiagramType.CLASS, diagram.type());

        var before = diagram.updatedAt();
        diagram.rename(new DiagramName("Renamed"));
        assertEquals("Renamed", diagram.name().value());

        diagram.updateCode(new PlantUmlCode("@startuml\nclass B\n@end"));
        assertEquals("@startuml\nclass B\n@end", diagram.code().value());
        assertTrue(!diagram.updatedAt().isBefore(before));
    }
}

