package com.arcsystems.UmlCreator.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SQLiteDiagramRepositoryIntegrationTest {

    @TempDir
    Path tempDir;

    private SQLiteDiagramRepository repository;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("integration.db");
        repository = new SQLiteDiagramRepository("jdbc:sqlite:" + dbFile);
        repository.initializeSchema();
    }

    @Test
    void shouldSaveAndFindById() {
        Diagram diagram = Diagram.create(
                new DiagramName("Repository IT"),
                new PlantUmlCode("@startuml\nclass A\n@end"),
                DiagramType.CLASS
        );

        repository.save(diagram);

        Diagram loaded = repository.findById(diagram.id()).orElseThrow();
        assertEquals(diagram.id(), loaded.id());
        assertEquals("Repository IT", loaded.name().value());
        assertEquals(DiagramType.CLASS, loaded.type());
    }

    @Test
    void shouldReturnExistsByNameAndDelete() {
        Diagram diagram = Diagram.create(
                new DiagramName("Delete Me"),
                new PlantUmlCode("@startuml\nAlice -> Bob : Hi\n@end"),
                DiagramType.SEQUENCE
        );
        repository.save(diagram);

        assertTrue(repository.existsByName(new DiagramName("Delete Me")));

        repository.delete(diagram.id());

        assertFalse(repository.findById(diagram.id()).isPresent());
        assertFalse(repository.existsByName(new DiagramName("Delete Me")));
    }

    @Test
    void shouldListAllSavedDiagrams() {
        Diagram first = Diagram.create(
                new DiagramName("First"),
                new PlantUmlCode("@startuml\n@end"),
                DiagramType.OTHER
        );
        Diagram second = Diagram.create(
                new DiagramName("Second"),
                new PlantUmlCode("@startuml\ncomponent Service\n@end"),
                DiagramType.COMPONENT
        );

        repository.save(first);
        repository.save(second);

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void shouldUpdateExistingDiagramOnSave() {
        Diagram diagram = Diagram.create(
                new DiagramName("Editable"),
                new PlantUmlCode("@startuml\nclass A\n@end"),
                DiagramType.CLASS
        );
        repository.save(diagram);

        diagram.updateCode(new PlantUmlCode("@startuml\nclass B\n@end"));
        repository.save(diagram);

        Diagram loaded = repository.findById(diagram.id()).orElseThrow();
        assertEquals("@startuml\nclass B\n@end", loaded.code().value());
    }
}

