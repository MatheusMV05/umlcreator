package com.arcsystems.UmlCreator.domain.diagram;

import com.arcsystems.UmlCreator.domain.shared.DomainException;

public record DiagramName(String value) {
    public DiagramName {
        if (value == null) {
            throw new DomainException("Diagram name cannot be null");
        }

        value = value.trim();
        if (value.isEmpty()) {
            throw new DomainException("Diagram name cannot be blank");
        }

        if (value.length() > 100) {
            throw new DomainException("Diagram name must have between 1 and 100 characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
