package com.arcsystems.UmlCreator.application.port.out;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;

public interface DiagramRenderer {
    RenderResult render(PlantUmlCode code, ExportFormat format);
}

