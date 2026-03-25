package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.DiagramSummaryViewModel;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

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

}

