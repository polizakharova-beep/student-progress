package ru.university.studentprogress.config;

import java.nio.file.Path;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.sqlite.SQLiteDataSource;

@Configuration
public class DatabaseConfig {
    @Bean DataSource dataSource(@Value("${app.database-path}") String configuredPath) {
        Path path = Path.of(configuredPath).toAbsolutePath();
        try { if (path.getParent() != null) java.nio.file.Files.createDirectories(path.getParent()); }
        catch (java.io.IOException e) { throw new IllegalStateException("Не удалось создать каталог базы данных", e); }
        SQLiteDataSource source = new SQLiteDataSource();
        source.setUrl("jdbc:sqlite:" + path);
        return new DataSource() {
            public java.sql.Connection getConnection() throws SQLException { return configure(source.getConnection()); }
            public java.sql.Connection getConnection(String u, String p) throws SQLException { return configure(source.getConnection()); }
            private java.sql.Connection configure(java.sql.Connection c) throws SQLException { try (var s=c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); s.execute("PRAGMA busy_timeout=5000"); } return c; }
            public <T> T unwrap(Class<T> t) throws SQLException { return source.unwrap(t); }
            public boolean isWrapperFor(Class<?> t) throws SQLException { return source.isWrapperFor(t); }
            public java.io.PrintWriter getLogWriter() throws SQLException { return source.getLogWriter(); }
            public void setLogWriter(java.io.PrintWriter w) throws SQLException { source.setLogWriter(w); }
            public void setLoginTimeout(int s) throws SQLException { source.setLoginTimeout(s); }
            public int getLoginTimeout() throws SQLException { return source.getLoginTimeout(); }
            public java.util.logging.Logger getParentLogger() { return java.util.logging.Logger.getGlobal(); }
        };
    }
    @Bean DataSourceInitializer schemaInitializer(DataSource dataSource) {
        var initializer = new DataSourceInitializer(); initializer.setDataSource(dataSource);
        var populator = new ResourceDatabasePopulator(); populator.addScript(new org.springframework.core.io.ClassPathResource("schema.sql"));
        initializer.setDatabasePopulator(populator); return initializer;
    }
}
