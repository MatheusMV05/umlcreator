package com.arcsystems.UmlCreator.presentation.controller;

import com.arcsystems.UmlCreator.application.dto.CreateDiagramCommand;
import com.arcsystems.UmlCreator.application.dto.DiagramSummaryViewModel;
import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.ExportResult;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.application.dto.UpdateDiagramCodeCommand;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import com.arcsystems.UmlCreator.application.port.in.CreateDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.DeleteDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.ExportDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.GetDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.RenameDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.RenderDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.UpdateDiagramCodePort;
import com.arcsystems.UmlCreator.application.usecase.ListDiagramsUseCase;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diagrams")
public class DiagramController {
    private final CreateDiagramPort createDiagramPort;
    private final UpdateDiagramCodePort updateDiagramCodePort;
    private final ListDiagramsUseCase listDiagramsUseCase;
    private final ExportDiagramPort exportDiagramPort;
    private final DeleteDiagramPort deleteDiagramPort;
    private final RenameDiagramPort renameDiagramPort;
    private final GetDiagramPort getDiagramPort;
    private final RenderDiagramPort renderDiagramPort;

    public DiagramController(
            CreateDiagramPort createDiagramPort,
            UpdateDiagramCodePort updateDiagramCodePort,
            ListDiagramsUseCase listDiagramsUseCase,
            ExportDiagramPort exportDiagramPort,
            DeleteDiagramPort deleteDiagramPort,
            RenameDiagramPort renameDiagramPort,
            GetDiagramPort getDiagramPort,
            RenderDiagramPort renderDiagramPort
    ) {
        this.createDiagramPort = createDiagramPort;
        this.updateDiagramCodePort = updateDiagramCodePort;
        this.listDiagramsUseCase = listDiagramsUseCase;
        this.exportDiagramPort = exportDiagramPort;
        this.deleteDiagramPort = deleteDiagramPort;
        this.renameDiagramPort = renameDiagramPort;
        this.getDiagramPort = getDiagramPort;
        this.renderDiagramPort = renderDiagramPort;
    }

    @PostMapping
    public ResponseEntity<DiagramViewModel> create(@RequestBody CreateDiagramRequest request) {
        DiagramViewModel created = createDiagramPort.create(
                new CreateDiagramCommand(request.name(), parseType(request.type()))
        );
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<DiagramSummaryViewModel>> list() {
        return ResponseEntity.ok(listDiagramsUseCase.listAll());
    }

    @PatchMapping("/{id}/code")
    public ResponseEntity<Void> updateCode(@PathVariable String id, @RequestBody UpdateCodeRequest request) {
        updateDiagramCodePort.update(new UpdateDiagramCodeCommand(id, request.code()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/preview")
    public ResponseEntity<?> preview(@RequestBody PreviewRequest request) {
        PlantUmlCode code = new PlantUmlCode(request.code());
        RenderResult result = renderDiagramPort.render(code, ExportFormat.SVG);
        if (!result.success()) {
            return ResponseEntity.badRequest().body(Map.of("error", result.errorMessage()));
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/svg+xml"))
                .body(result.bytes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiagramViewModel> getById(@PathVariable String id) {
        return getDiagramPort.get(DiagramId.fromString(id))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteDiagramPort.delete(DiagramId.fromString(id));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<Void> rename(@PathVariable String id, @RequestBody RenameRequest request) {
        renameDiagramPort.rename(DiagramId.fromString(id), request.name());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<?> export(
            @PathVariable String id,
            @RequestParam(name = "format", defaultValue = "PNG") String format
    ) {
        ExportFormat exportFormat = parseExportFormat(format);
        String extension = exportFormat.name().toLowerCase();
        String fileName = buildDownloadFileName(id, extension);

        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("umlcreator-export-", "." + extension);

            ExportResult result = exportDiagramPort.export(
                    DiagramId.fromString(id),
                    exportFormat,
                    tempFile
            );

            if (!result.success()) {
                return ResponseEntity.badRequest().body(Map.of("error", result.errorMessage()));
            }

            byte[] bytes = Files.readAllBytes(tempFile);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(contentTypeFor(exportFormat))
                    .body(bytes);
        } catch (IOException ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Unable to export diagram"));
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Cleanup failure should not affect request result.
                }
            }
        }
    }

    private String buildDownloadFileName(String diagramId, String extension) {
        String baseName = listDiagramsUseCase.listAll().stream()
                .filter(item -> item.id().equals(diagramId))
                .map(item -> sanitizeFileName(item.name()))
                .findFirst()
                .orElse("diagram-" + diagramId);

        if (baseName.isBlank()) {
            baseName = "diagram-" + diagramId;
        }

        return baseName + "." + extension;
    }

    private String sanitizeFileName(String rawName) {
        String sanitized = rawName
                .replaceAll("[\\\\/:*?\"<>|\\r\\n]+", "-")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");

        return sanitized;
    }

    private DiagramType parseType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            return DiagramType.OTHER;
        }

        return DiagramType.valueOf(rawType.trim().toUpperCase());
    }

    private ExportFormat parseExportFormat(String rawFormat) {
        if (rawFormat == null || rawFormat.isBlank()) {
            return ExportFormat.PNG;
        }

        return ExportFormat.valueOf(rawFormat.trim().toUpperCase());
    }

    private MediaType contentTypeFor(ExportFormat format) {
        return switch (format) {
            case PNG -> MediaType.IMAGE_PNG;
            case SVG -> MediaType.parseMediaType("image/svg+xml");
        };
    }

    public record CreateDiagramRequest(String name, String type) {
    }

    public record UpdateCodeRequest(String code) {
    }

    public record RenameRequest(String name) {
    }

    public record PreviewRequest(String code) {
    }
}
