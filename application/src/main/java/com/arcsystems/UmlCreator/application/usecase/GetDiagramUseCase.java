package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.application.port.in.GetDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import java.util.Objects;
import java.util.Optional;

public class GetDiagramUseCase implements GetDiagramPort {
    private final DiagramRepository repository;

    public GetDiagramUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    @Override
    public Optional<DiagramViewModel> get(DiagramId id) {
        Objects.requireNonNull(id, "Diagram id cannot be null");
        return repository.findById(id).map(DiagramMapper::toViewModel);
    }
}
