package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;

public interface RenderDiagramPort {
    RenderResult render(PlantUmlCode code, ExportFormat format);
}

