package com.arcsystems.UmlCreator.domain.diagram;

import com.arcsystems.UmlCreator.domain.shared.DomainException;

public record PlantUmlCode(String value) {
    public PlantUmlCode {
        if (value == null) {
            throw new DomainException("PlantUML code cannot be null");
        }

        value = value.trim();
        // Last non-blank line must start with @end (covers @enduml, @endmindmap, @endgantt, etc.)
        String lastLine = value.substring(value.lastIndexOf('\n') + 1).trim();
        if (!value.startsWith("@start") || !lastLine.startsWith("@end")) {
            throw new DomainException("PlantUML code must start with @start and end with @end");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
