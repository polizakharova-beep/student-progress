package ru.university.studentprogress.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CsvImportService {
    public record Result(int added, int duplicates, List<String> errors) {}
    private final CatalogService catalog;
    public CsvImportService(CatalogService catalog) { this.catalog = catalog; }
    @Transactional(rollbackFor = IOException.class)
    public Result importStudents(InputStream input, long size) throws IOException {
        if (size > 5 * 1024 * 1024) throw new IllegalArgumentException("Файл не должен превышать 5 МБ");
        List<String> errors = new ArrayList<>(); int added = 0, duplicates = 0; Set<String> books = new HashSet<>();
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8); CSVParser parser = CSVFormat.DEFAULT.builder().setDelimiter(';').setHeader().setSkipHeaderRecord(true).setTrim(true).build().parse(reader)) {
            List<String> expected = List.of("group_code", "record_book_number", "last_name", "first_name", "middle_name");
            var headers = new ArrayList<>(parser.getHeaderNames()); boolean bom = headers.size() == 5 && headers.get(0).startsWith("\uFEFF"); if (bom) headers.set(0, headers.get(0).substring(1)); if (!headers.equals(expected)) throw new IllegalArgumentException("Неверные заголовки CSV");
            for (CSVRecord row : parser) {
                int line = (int) row.getRecordNumber() + 1; if(!row.isConsistent()){errors.add("Строка " + line + ": неверное число полей");continue;} String groupCode = row.get(bom ? "\uFEFFgroup_code" : "group_code"), book = row.get("record_book_number"), last = row.get("last_name"), first = row.get("first_name"), middle = row.get("middle_name");
                if (groupCode.isBlank() || book.isBlank() || last.isBlank() || first.isBlank()) { errors.add("Строка " + line + ": обязательное поле пусто"); continue; }
                if (!books.add(book) || catalog.studentBookExists(book)) { duplicates++; continue; }
                var group = catalog.groupByCode(groupCode); if (group == null) { errors.add("Строка " + line + ": группа не найдена"); continue; }
                catalog.insertImportedStudent(book, last, first, middle, ((Number) group.get("id")).longValue()); added++;
            }
        }
        return new Result(added, duplicates, errors);
    }
}
