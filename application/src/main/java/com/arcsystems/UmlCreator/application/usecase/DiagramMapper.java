package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.DiagramSummaryViewModel;
import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;

final class DiagramMapper {
    private DiagramMapper() {
    }

    static DiagramViewModel toViewModel(Diagram diagram) {
        return new DiagramViewModel(
                diagram.id().toString(),
                diagram.name().value(),
                diagram.code().value(),
                diagram.type(),
                diagram.createdAt(),
                diagram.updatedAt()
        );
    }

    static DiagramSummaryViewModel toSummaryViewModel(Diagram diagram) {
        return new DiagramSummaryViewModel(
                diagram.id().toString(),
                diagram.name().value(),
                diagram.type(),
                diagram.updatedAt()
        );
    }
}

