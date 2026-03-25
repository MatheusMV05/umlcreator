package com.arcsystems.UmlCreator.application.port.out;

import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import java.util.List;
import java.util.Optional;

public interface DiagramRepository {
    void save(Diagram diagram);

    Optional<Diagram> findById(DiagramId id);

    List<Diagram> findAll();

    void delete(DiagramId id);

    boolean existsByName(DiagramName name);
}

