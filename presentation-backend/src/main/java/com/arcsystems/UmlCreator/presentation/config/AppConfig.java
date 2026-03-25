package com.arcsystems.UmlCreator.presentation.config;

import com.arcsystems.UmlCreator.application.port.in.CreateDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.ExportDiagramPort;
import com.arcsystems.UmlCreator.application.port.in.UpdateDiagramCodePort;
import com.arcsystems.UmlCreator.application.port.out.DiagramRenderer;
import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.application.usecase.CreateDiagramUseCase;
import com.arcsystems.UmlCreator.application.usecase.DeleteDiagramUseCase;
import com.arcsystems.UmlCreator.application.usecase.ExportDiagramUseCase;
import com.arcsystems.UmlCreator.application.usecase.ListDiagramsUseCase;
import com.arcsystems.UmlCreator.application.usecase.RenameDiagramUseCase;
import com.arcsystems.UmlCreator.application.usecase.UpdateDiagramCodeUseCase;
import java.lang.reflect.Method;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public DiagramRepository diagramRepository(String sqliteJdbcUrl) {
        DiagramRepository repository = instantiate(
                "com.arcsystems.UmlCreator.infrastructure.persistence.SQLiteDiagramRepository",
                new Class<?>[]{String.class},
                new Object[]{sqliteJdbcUrl},
                DiagramRepository.class
        );

        invokeNoArg(repository, "initializeSchema");
        return repository;
    }

    @Bean
    public DiagramRenderer diagramRenderer() {
        return instantiate(
                "com.arcsystems.UmlCreator.infrastructure.renderer.PlantUMLRendererAdapter",
                new Class<?>[]{},
                new Object[]{},
                DiagramRenderer.class
        );
    }

    @Bean
    public CreateDiagramPort createDiagramPort(DiagramRepository diagramRepository) {
        return new CreateDiagramUseCase(diagramRepository);
    }

    @Bean
    public UpdateDiagramCodePort updateDiagramCodePort(DiagramRepository diagramRepository) {
        return new UpdateDiagramCodeUseCase(diagramRepository);
    }

    @Bean
    public ListDiagramsUseCase listDiagramsUseCase(DiagramRepository diagramRepository) {
        return new ListDiagramsUseCase(diagramRepository);
    }

    @Bean
    public ExportDiagramPort exportDiagramPort(DiagramRepository diagramRepository, DiagramRenderer diagramRenderer) {
        return new ExportDiagramUseCase(diagramRepository, diagramRenderer);
    }

    @Bean
    public DeleteDiagramUseCase deleteDiagramUseCase(DiagramRepository diagramRepository) {
        return new DeleteDiagramUseCase(diagramRepository);
    }

    @Bean
    public RenameDiagramUseCase renameDiagramUseCase(DiagramRepository diagramRepository) {
        return new RenameDiagramUseCase(diagramRepository);
    }

    private <T> T instantiate(String className, Class<?>[] paramTypes, Object[] args, Class<T> targetType) {
        try {
            Class<?> type = Class.forName(className);
            Object instance = type.getConstructor(paramTypes).newInstance(args);
            return targetType.cast(instance);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not instantiate class: " + className, ex);
        }
    }

    private void invokeNoArg(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            method.invoke(target);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not invoke method: " + methodName, ex);
        }
    }
}
