package com.arcsystems.UmlCreator.domain.diagram;
import java.util.Objects;

public record DiagramName(String name) {
    public DiagramName {
        Objects.requireNonNull(name, "DiagramName cannot be null");
        if(name.length() < 1 || name.length() > 100) {
            throw new IllegalArgumentException("DiagramName must be between 1 and 100 characters");
        }
    }
}
