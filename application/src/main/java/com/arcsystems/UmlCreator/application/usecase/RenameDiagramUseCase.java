package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.port.in.RenameDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.util.Objects;

public class RenameDiagramUseCase implements RenameDiagramPort {
    private final DiagramRepository repository;

    public RenameDiagramUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    public void rename(DiagramId id, String newName) {
        Objects.requireNonNull(id, "Diagram id cannot be null");

        DiagramName diagramName = new DiagramName(newName);
        if (repository.existsByName(diagramName)) {
            throw new DomainException("A diagram with this name already exists");
        }

        Diagram diagram = repository.findById(id)
                .orElseThrow(() -> new DomainException("Diagram not found"));

        diagram.rename(diagramName);
        repository.save(diagram);
    }
}

