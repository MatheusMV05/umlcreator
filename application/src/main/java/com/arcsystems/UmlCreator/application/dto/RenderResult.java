package com.arcsystems.UmlCreator.application.dto;

public record RenderResult(boolean success, byte[] bytes, String errorMessage) {
    public static RenderResult success(byte[] bytes) {
        return new RenderResult(true, bytes, null);
    }

    public static RenderResult failure(String errorMessage) {
        return new RenderResult(false, new byte[0], errorMessage);
    }
}

