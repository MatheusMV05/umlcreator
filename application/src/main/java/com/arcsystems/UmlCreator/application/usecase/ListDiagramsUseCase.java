package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.DiagramSummaryViewModel;
import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ListDiagramsUseCase {
    private final DiagramRepository repository;

    public ListDiagramsUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    public List<DiagramSummaryViewModel> listAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(d -> d.updatedAt(), Comparator.reverseOrder()))
                .map(DiagramMapper::toSummaryViewModel)
                .toList();
    }

    public Optional<DiagramViewModel> findById(DiagramId id) {
        return repository.findById(id).map(DiagramMapper::toViewModel);
    }
}

