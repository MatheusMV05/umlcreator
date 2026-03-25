package com.arcsystems.UmlCreator.application.port.in;

import com.arcsystems.UmlCreator.application.dto.UpdateDiagramCodeCommand;

public interface UpdateDiagramCodePort {
    void update(UpdateDiagramCodeCommand command);
}

