package ru.university.studentprogress;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.university.studentprogress.service.*;

@SpringBootTest
class AcademicFlowTest {
    @TempDir static Path directory;
    @DynamicPropertySource static void database(DynamicPropertyRegistry properties) {
        properties.add("app.database-path", () -> directory.resolve("test.db").toString());
    }
    @Autowired CatalogService catalog;
    @Autowired CsvImportService importer;
    @Autowired AcademicService academic;

    @Test void semesterJournal() throws Exception {
        catalog.saveGroup(null,"G","Группа");
        catalog.saveGroup(null,"H","Другая группа");
        String csv = "\uFEFFgroup_code;record_book_number;last_name;first_name;middle_name\n"
                + "G;1;A;Иван;\nG;2;B;Елена;\nG;2;B;Елена;\nX;3;C;Пётр;\n";
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        var result = importer.importStudents(new ByteArrayInputStream(bytes),bytes.length);
        assertEquals(2,result.added()); assertEquals(1,result.duplicates()); assertEquals(1,result.errors().size());
        catalog.saveStudent(null,"3","C","Пётр","",2,true);
        assertThrows(org.springframework.dao.DataAccessException.class, () -> catalog.saveStudent(null,"1","D","Иван","",2,true));
        catalog.saveDiscipline(null,"","Физика");
        academic.assign(1,1);
        assertEquals("—",StatisticsSummary.of(academic.stats(1,1,"","",null)).attendance());
        for(int pair=1;pair<=2;pair++) {
            academic.saveLesson(null,1,"2026-12-01",pair,"LECTURE","");
            academic.saveWork(null,1,pair,"Работа "+pair,"","");
        }
        academic.attendance(1,Map.of(1L,"ABSENT"),Map.of());
        academic.attendance(1,Map.of(1L,"PRESENT",2L,"ABSENT"),Map.of());
        academic.attendance(2,Map.of(1L,"LATE",2L,"EXCUSED"),Map.of());
        assertThrows(IllegalArgumentException.class,() -> academic.attendance(1,Map.of(3L,"PRESENT"),Map.of()));
        assertThrows(IllegalArgumentException.class,() -> academic.defend(1,3,null));
        academic.defend(1,1,null); academic.defend(1,2,null); academic.defend(2,2,null);
        var rows=academic.stats(1,1,"","",null);
        assertEquals("100%",rows.getFirst().get("attendancePercent")); assertEquals("0%",rows.getLast().get("attendancePercent"));
        assertEquals("50%",rows.getFirst().get("defensePercent")); assertEquals("100%",rows.getLast().get("defensePercent"));
        assertEquals(new StatisticsSummary("50%","75%"),StatisticsSummary.of(rows));
    }
}
