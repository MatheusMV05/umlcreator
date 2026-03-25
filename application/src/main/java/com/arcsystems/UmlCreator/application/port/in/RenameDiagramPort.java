package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.domain.diagram.DiagramId;

public interface RenameDiagramPort {
    void rename(DiagramId id, String newName);
}
