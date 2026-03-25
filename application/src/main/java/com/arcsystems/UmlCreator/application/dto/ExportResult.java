package com.arcsystems.UmlCreator.application.dto;

import java.nio.file.Path;

public record ExportResult(boolean success, Path outputPath, String errorMessage) {
    public static ExportResult success(Path outputPath) {
        return new ExportResult(true, outputPath, null);
    }

    public static ExportResult failure(String errorMessage) {
        return new ExportResult(false, null, errorMessage);
    }
}

