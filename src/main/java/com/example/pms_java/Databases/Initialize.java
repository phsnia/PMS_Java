package com.example.pms_java.Databases;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.init", havingValue = "true")
public class Initialize implements ApplicationRunner {
    private final DataSource dataSource;
    private final Path script;

    public Initialize(
            DataSource dataSource,
            @Value("${app.init.file:src/main/java/com/example/pms_java/Databases/local.psql}") String script) {
        this.dataSource = dataSource;
        this.script = Path.of(script);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String sql = Files.readString(script);
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            for (String query : sql.split(";")) {
                if (!query.isBlank()) {
                    statement.execute(query);
                }
            }
        }
    }
}
