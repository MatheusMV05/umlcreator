package com.arcsystems.UmlCreator.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arcsystems.UmlCreator.application.dto.CreateDiagramCommand;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CreateDiagramUseCaseTest {

    @Test
    void shouldCreateDiagramWithTemplate() {
        InMemoryDiagramRepository repository = new InMemoryDiagramRepository();
        CreateDiagramUseCase useCase = new CreateDiagramUseCase(repository);

        var result = useCase.create(new CreateDiagramCommand("My Diagram", DiagramType.CLASS));

        assertEquals("My Diagram", result.name());
        assertEquals(1, repository.storage.size());
    }

    @Test
    void shouldRejectDuplicateName() {
        InMemoryDiagramRepository repository = new InMemoryDiagramRepository();
        repository.save(Diagram.create(
                new DiagramName("Duplicated"),
                new com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode("@startuml\n@end"),
                DiagramType.OTHER
        ));

        CreateDiagramUseCase useCase = new CreateDiagramUseCase(repository);

        assertThrows(
                DomainException.class,
                () -> useCase.create(new CreateDiagramCommand("Duplicated", DiagramType.SEQUENCE))
        );
    }

    private static final class InMemoryDiagramRepository implements DiagramRepository {
        private final List<Diagram> storage = new ArrayList<>();

        @Override
        public void save(Diagram diagram) {
            storage.removeIf(existing -> existing.id().equals(diagram.id()));
            storage.add(diagram);
        }

        @Override
        public Optional<Diagram> findById(DiagramId id) {
            return storage.stream().filter(d -> d.id().equals(id)).findFirst();
        }

        @Override
        public List<Diagram> findAll() {
            return List.copyOf(storage);
        }

        @Override
        public void delete(DiagramId id) {
            storage.removeIf(existing -> existing.id().equals(id));
        }

        @Override
        public boolean existsByName(DiagramName name) {
            return storage.stream().anyMatch(d -> d.name().equals(name));
        }
    }
}

