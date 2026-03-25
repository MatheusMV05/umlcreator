package com.arcsystems.UmlCreator.infrastructure.persistence;

import com.arcsystems.UmlCreator.application.port.out.DiagramRepository;
import com.arcsystems.UmlCreator.domain.diagram.Diagram;
import com.arcsystems.UmlCreator.domain.diagram.DiagramId;
import com.arcsystems.UmlCreator.domain.diagram.DiagramName;
import com.arcsystems.UmlCreator.domain.diagram.DiagramType;
import com.arcsystems.UmlCreator.domain.diagram.PlantUmlCode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLiteDiagramRepository implements DiagramRepository {
    private final String jdbcUrl;

    public SQLiteDiagramRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public void initializeSchema() {
        String ddl = """
                CREATE TABLE IF NOT EXISTS diagrams (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    code TEXT NOT NULL,
                    type TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """;

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            statement.execute(ddl);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not initialize diagrams schema", ex);
        }
    }

    @Override
    public void save(Diagram diagram) {
        String sql = """
                INSERT INTO diagrams (id, name, code, type, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    name = excluded.name,
                    code = excluded.code,
                    type = excluded.type,
                    updated_at = excluded.updated_at
                """;

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, diagram.id().toString());
            statement.setString(2, diagram.name().value());
            statement.setString(3, diagram.code().value());
            statement.setString(4, diagram.type().name());
            statement.setString(5, diagram.createdAt().toString());
            statement.setString(6, diagram.updatedAt().toString());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save diagram", ex);
        }
    }

    @Override
    public Optional<Diagram> findById(DiagramId id) {
        String sql = "SELECT id, name, code, type, created_at, updated_at FROM diagrams WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not find diagram by id", ex);
        }
    }

    @Override
    public List<Diagram> findAll() {
        String sql = "SELECT id, name, code, type, created_at, updated_at FROM diagrams";
        List<Diagram> items = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                items.add(map(resultSet));
            }
            return items;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not list diagrams", ex);
        }
    }

    @Override
    public void delete(DiagramId id) {
        String sql = "DELETE FROM diagrams WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not delete diagram", ex);
        }
    }

    @Override
    public boolean existsByName(DiagramName name) {
        String sql = "SELECT 1 FROM diagrams WHERE name = ? LIMIT 1";

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.value());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not check diagram name", ex);
        }
    }

    private Diagram map(ResultSet resultSet) throws SQLException {
        return Diagram.rehydrate(
                DiagramId.fromString(resultSet.getString("id")),
                new DiagramName(resultSet.getString("name")),
                new PlantUmlCode(resultSet.getString("code")),
                DiagramType.valueOf(resultSet.getString("type")),
                Instant.parse(resultSet.getString("created_at")),
                Instant.parse(resultSet.getString("updated_at"))
        );
    }
}
