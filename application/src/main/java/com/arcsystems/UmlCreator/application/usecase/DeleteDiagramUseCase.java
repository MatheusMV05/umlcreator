package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.port.in.DeleteDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.util.Objects;

public class DeleteDiagramUseCase implements DeleteDiagramPort {
    private final DiagramRepository repository;

    public DeleteDiagramUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    public void delete(DiagramId id) {
        Objects.requireNonNull(id, "Diagram id cannot be null");

        if (repository.findById(id).isEmpty()) {
            throw new DomainException("Diagram not found");
        }

        repository.delete(id);
    }
}

