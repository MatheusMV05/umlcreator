package com.arcsystems.UmlCreator.domain.diagram;
import java.util.Objects;

public record PlantUmlCode(String code) {
    // TODO: Revisar codigo e corrigir a logica de validação
    public PlantUmlCode {
        Objects.requireNonNull(code, "PlantUmlCode cannot be null");
        if(!code.startsWith("@startuml") && !code.endsWith("@enduml")) {
            throw new IllegalArgumentException("PlantUmlCode must start with @startuml and end with @enduml");
        }
    }
}
