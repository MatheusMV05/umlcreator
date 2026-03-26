package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.application.port.in.RenderDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRenderer;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import java.util.Objects;

public class RenderDiagramUseCase implements RenderDiagramPort {
    private final DiagramRenderer renderer;

    public RenderDiagramUseCase(DiagramRenderer renderer) {
        this.renderer = Objects.requireNonNull(renderer, "DiagramRenderer cannot be null");
    }

    @Override
    public RenderResult render(PlantUmlCode code, ExportFormat format) {
        try {
            return renderer.render(code, format);
        } catch (RuntimeException ex) {
            return RenderResult.failure("Render failed: " + ex.getMessage());
        }
    }
}

