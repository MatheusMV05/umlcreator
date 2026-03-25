# UMLCreator (incremento atual)

Este incremento consolida o nucleo DDD/Clean nos modulos `domain` e `application`.

## Implementado

- Entidade `Diagram` com comportamentos de dominio (`create`, `rename`, `updateCode`).
- Value Objects com invariantes: `DiagramId`, `DiagramName`, `PlantUmlCode`.
- Excecao de dominio `DomainException`.
- Ports de entrada/saida no modulo `application`.
- Casos de uso:
  - `CreateDiagramUseCase`
  - `UpdateDiagramCodeUseCase`
  - `RenderDiagramUseCase`
  - `ExportDiagramUseCase`
  - `ListDiagramsUseCase`
  - `DeleteDiagramUseCase`
  - `RenameDiagramUseCase`
- Testes unitarios iniciais para `domain` e `application`.

## Executar testes

```powershell
mvn -f E:\Projetos\UmlCreator\pom.xml test -pl domain,application -am
```

## Proximo incremento sugerido

1. Implementar `SQLiteDiagramRepository` no modulo `infrastructure`.
2. Implementar `PlantUMLRendererAdapter` no modulo `infrastructure`.
3. Conectar casos de uso na camada `presentation-backend` via `AppConfig`.
4. Criar controllers JavaFX no modulo `presentation-frontend`.

