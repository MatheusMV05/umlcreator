package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.application.dto.CreateDiagramCommand;
import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;

public interface CreateDiagramPort {
    DiagramViewModel create(CreateDiagramCommand command);
}

