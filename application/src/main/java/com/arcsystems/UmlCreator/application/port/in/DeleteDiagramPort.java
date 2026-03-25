package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.domain.diagram.DiagramId;

public interface DeleteDiagramPort {
    void delete(DiagramId id);
}
