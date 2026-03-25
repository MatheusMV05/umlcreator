package com.arcsystems.UmlCreator.infrastructure.renderer;

import com.arcsystems.UmlCreator.application.dto.ExportFormat;
import com.arcsystems.UmlCreator.application.dto.RenderResult;
import com.arcsystems.UmlCreator.application.port.out.DiagramRenderer;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

public class PlantUMLRendererAdapter implements DiagramRenderer {

    @Override
    public RenderResult render(PlantUmlCode code, ExportFormat format) {
        try {
            byte[] bytes = switch (format) {
                case PNG -> renderToPng(code);
                case SVG -> renderToSvg(code).getBytes(StandardCharsets.UTF_8);
            };
            return RenderResult.success(bytes);
        } catch (IOException ex) {
            return RenderResult.failure("Erro ao renderizar: " + ex.getMessage());
        }
    }

    private byte[] renderToPng(PlantUmlCode code) throws IOException {
        SourceStringReader reader = new SourceStringReader(code.value());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        reader.outputImage(output);
        return output.toByteArray();
    }

    private String renderToSvg(PlantUmlCode code) throws IOException {
        SourceStringReader reader = new SourceStringReader(code.value());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        reader.outputImage(output, new FileFormatOption(FileFormat.SVG));
        return output.toString(StandardCharsets.UTF_8);
    }
}

