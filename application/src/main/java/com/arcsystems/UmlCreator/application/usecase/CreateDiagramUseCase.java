package com.arcsystems.UmlCreator.application.usecase;

import com.arcsystems.UmlCreator.application.dto.CreateDiagramCommand;
import com.arcsystems.UmlCreator.application.dto.DiagramViewModel;
import com.arcsystems.UmlCreator.application.port.in.CreateDiagramPort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import com.arcsystems.UmlCreator.domain.shared.DomainException;
import java.util.Objects;

public class CreateDiagramUseCase implements CreateDiagramPort {
    private final DiagramRepository repository;

    public CreateDiagramUseCase(DiagramRepository repository) {
        this.repository = Objects.requireNonNull(repository, "DiagramRepository cannot be null");
    }

    @Override
    public DiagramViewModel create(CreateDiagramCommand command) {
        Objects.requireNonNull(command, "CreateDiagramCommand cannot be null");

        DiagramName name = new DiagramName(command.name());
        if (repository.existsByName(name)) {
            throw new DomainException("A diagram with this name already exists");
        }

        DiagramType type = command.type() == null ? DiagramType.OTHER : command.type();
        PlantUmlCode template = new PlantUmlCode(templateFor(type));
        Diagram diagram = Diagram.create(name, template, type);

        repository.save(diagram);
        return DiagramMapper.toViewModel(diagram);
    }

    private String templateFor(DiagramType type) {
        return switch (type) {
            case CLASS -> "@startuml\nclass NewClass {\n}\n@enduml";
            case SEQUENCE -> "@startuml\nAlice -> Bob : Hello\n@enduml";
            case USE_CASE -> "@startuml\nactor User\nUser --> (Main use case)\n@enduml";
            case ACTIVITY -> "@startuml\nstart\n:Activity;\nstop\n@enduml";
            case COMPONENT -> "@startuml\ncomponent Service\n@enduml";
            case STATE -> "@startuml\n[*] --> Initial\n@enduml";
            case ER -> "@startuml\nentity User {\n  * id : UUID\n}\n@enduml";
            case MIND_MAP -> "@startmindmap\n* Topic\n@endmindmap";
            case OTHER -> "@startuml\n@enduml";
        };
    }
}

