package ru.university.studentprogress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentProgressApplication {
    public static void main(String[] args) throws java.io.IOException {
        boolean desktop = Boolean.getBoolean("studentprogress.desktop");
        if (desktop && System.getenv("APP_DATABASE_PATH") == null && System.getProperty("app.database-path") == null) {
            System.setProperty("app.database-path", java.nio.file.Path.of(System.getenv("LOCALAPPDATA"),
                    "StudentProgress", "student-progress.db").toString());
        }
        SpringApplication.run(StudentProgressApplication.class, args);
        if (desktop) new ProcessBuilder("rundll32.exe", "url.dll,FileProtocolHandler", "http://localhost:8080").start();
    }
}
