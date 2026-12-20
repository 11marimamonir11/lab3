package com.example.service;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@ApplicationScoped                                       //cdi scope annotation
public class MigrationRunner {
    private static final List<String> MIGRATIONS = List.of("V1__init.sql", "V2__lab4_reports.sql");
    @Resource(lookup = "java:jboss/datasources/Lab3DS")
    private DataSource dataSource;

    @Inject
    private UserService userService;

    void onStart(@Observes @Initialized(ApplicationScoped.class) Object event) throws SQLException {
        migrate();
        userService.ensureAdmin(System.getProperty("lab3.admin.username", "admin"),
                System.getProperty("lab3.admin.password"));
    }

    private void migrate() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (Statement st = connection.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS schema_version ("
                        + "version INT PRIMARY KEY, script VARCHAR(200) NOT NULL, "
                        + "applied_at TIMESTAMPTZ NOT NULL DEFAULT now())");
                st.execute("LOCK TABLE schema_version IN EXCLUSIVE MODE");
                int applied = currentVersion(st);
                for (int i = applied; i < MIGRATIONS.size(); i++) {
                    st.execute(readScript(MIGRATIONS.get(i)));
                    record(connection, i + 1, MIGRATIONS.get(i));
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static int currentVersion(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(version), 0) FROM schema_version")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void record(Connection connection, int version, String script) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO schema_version (version, script) VALUES (?, ?)")) {
            ps.setInt(1, version);
            ps.setString(2, script);
            ps.executeUpdate();
        }
    }

    private static String readScript(String name) {
        try (InputStream in = MigrationRunner.class.getResourceAsStream("/db/migration/" + name)) {
            if (in == null) {
                throw new IllegalStateException("Migration not found: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
