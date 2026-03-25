# UMLCreator (incremento atual)

Este incremento consolida DDD/Clean nos modulos `domain`, `application`, `infrastructure` e um backend inicial em `presentation-backend`.

## Implementado

- Dominio:
  - Entidade `Diagram` com comportamentos (`create`, `rename`, `updateCode`).
  - Value Objects com invariantes: `DiagramId`, `DiagramName`, `PlantUmlCode`.
  - Excecao de dominio `DomainException`.
- Application:
  - Ports de entrada/saida.
  - DTOs de comando/retorno.
  - Casos de uso: `CreateDiagramUseCase`, `UpdateDiagramCodeUseCase`, `RenderDiagramUseCase`, `ExportDiagramUseCase`, `ListDiagramsUseCase`, `DeleteDiagramUseCase`, `RenameDiagramUseCase`.
- Infrastructure:
  - `SQLiteDiagramRepository` (JDBC direto com schema bootstrap).
  - `PlantUMLRendererAdapter` (render PNG/SVG via PlantUML local).
- Presentation-backend:
  - `UmlCreatorBackendApplication` (Spring Boot).
  - `AppConfig` com wiring por interfaces e instanciacao de infraestrutura via reflexao.
  - `DatabaseConfig` com resolucao de caminho do SQLite por SO.
  - `DiagramController` com endpoints iniciais REST.
  - `ApiExceptionHandler` para erros de dominio.

## Validacao executada

```powershell
mvn -f E:\Projetos\UmlCreator\pom.xml test -pl presentation-backend -am
```

## Rodar backend

```powershell
mvn -f E:\Projetos\UmlCreator\pom.xml spring-boot:run -pl presentation-backend -am
```

## Endpoints iniciais

- `POST /api/diagrams`
- `GET /api/diagrams`
- `PATCH /api/diagrams/{id}/code`

Exemplo de create:

```powershell
curl -X POST http://localhost:8080/api/diagrams ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Meu Diagrama\",\"type\":\"CLASS\"}"
```

## Proximo incremento sugerido

1. Adicionar testes de integracao para `SQLiteDiagramRepository` e `DiagramController`.
2. Implementar exportacao de arquivo via endpoint backend.
3. Iniciar `presentation-frontend` com JavaFX/FXML conectado aos ports.
