package com.arcsystems.UmlCreator.domain.diagram;

import com.arcsystems.UmlCreator.domain.shared.DomainException;

public record PlantUmlCode(String value) {
    public PlantUmlCode {
        if (value == null) {
            throw new DomainException("PlantUML code cannot be null");
        }

        value = value.trim();
        if (!value.startsWith("@start") || !value.endsWith("@end")) {
            throw new DomainException("PlantUML code must start with @start and end with @end");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
