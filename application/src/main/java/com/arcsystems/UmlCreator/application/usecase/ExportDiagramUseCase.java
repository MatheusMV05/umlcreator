package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.ExportResult;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.application.port.in.ExportDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRenderer;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class ExportDiagramUseCase implements ExportDiagramPort {
    private final DiagramRepository repository;
    private final DiagramRenderer renderer;

    public ExportDiagramUseCase(DiagramRepository repository, DiagramRenderer renderer) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
        this.renderer = Objects.requireNonNull(renderer, "DiagramRenderer cannot be null");
    }

    @Override
    public ExportResult export(DiagramId id, ExportFormat format, Path outputPath) {
        Objects.requireNonNull(id, "Diagram id cannot be null");
        Objects.requireNonNull(format, "Export format cannot be null");
        Objects.requireNonNull(outputPath, "Output path cannot be null");

        Diagram diagram = repository.findById(id)
                .orElseThrow(() -> new DomainException("Diagram not found"));

        RenderResult renderResult = renderer.render(diagram.code(), format);
        if (!renderResult.success()) {
            return ExportResult.failure(renderResult.errorMessage());
        }

        try {
            Files.write(outputPath, renderResult.bytes());
            return ExportResult.success(outputPath);
        } catch (IOException ex) {
            return ExportResult.failure("Unable to export diagram: " + ex.getMessage());
        }
    }
}

