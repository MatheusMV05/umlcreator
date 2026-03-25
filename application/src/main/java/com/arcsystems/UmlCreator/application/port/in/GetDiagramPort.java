package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import java.util.Optional;

public interface GetDiagramPort {
    Optional<DiagramViewModel> get(DiagramId id);
}
