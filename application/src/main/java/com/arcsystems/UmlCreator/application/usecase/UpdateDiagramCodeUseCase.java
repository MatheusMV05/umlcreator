package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.UpdateDiagramCodeCommand;
import com.arcsystems.UmlCreator.application.port.in.UpdateDiagramCodePort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.util.Objects;

public class UpdateDiagramCodeUseCase implements UpdateDiagramCodePort {
    private final DiagramRepository repository;

    public UpdateDiagramCodeUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    @Override
    public void update(UpdateDiagramCodeCommand command) {
        Objects.requireNonNull(command, "UpdateDiagramCodeCommand cannot be null");

        DiagramId id = DiagramId.fromString(command.id());
        Diagram diagram = repository.findById(id)
                .orElseThrow(() -> new DomainException("Diagram not found"));

        diagram.updateCode(new PlantUmlCode(command.code()));
        repository.save(diagram);
    }
}

