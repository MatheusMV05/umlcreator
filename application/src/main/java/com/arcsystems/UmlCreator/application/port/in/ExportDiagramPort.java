package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.ExportResult;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import java.nio.file.Path;

public interface ExportDiagramPort {
    ExportResult export(DiagramId id, ExportFormat format, Path outputPath);
}

