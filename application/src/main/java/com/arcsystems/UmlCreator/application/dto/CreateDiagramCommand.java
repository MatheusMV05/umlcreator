package com.arcsystems.UmlCreator.application.dto;

import com.arcsystems.UmlCreator.domain.diagram.DiagramType;

public record CreateDiagramCommand(String name, DiagramType type) {
}

