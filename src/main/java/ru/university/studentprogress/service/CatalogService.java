package ru.university.studentprogress.service;

import java.util.List; import java.util.Map;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import ru.university.studentprogress.repository.JdbcRepository;

@Service
public class CatalogService {
    private final JdbcRepository repository;
    public CatalogService(JdbcRepository repository){this.repository=repository;}
    public List<Map<String,Object>> groups(){return repository.groups();} public List<Map<String,Object>> students(String q,Long g){return repository.students(q,g);} public List<Map<String,Object>> disciplines(){return repository.disciplines();} public List<Map<String,Object>> allGroups(){return repository.allGroups();}
    public Map<String,Object> group(long id){return repository.group(id);} public Map<String,Object> student(long id){return repository.student(id);} public Map<String,Object> discipline(long id){return repository.discipline(id);}
    @Transactional public void saveGroup(Long id,String code,String name){repository.saveGroup(id,code.trim(),name.trim());} @Transactional public void deleteGroup(long id){repository.deleteGroup(id);}
    @Transactional public void saveStudent(Long id,String book,String last,String first,String middle,long group,boolean active){if(book.isBlank() || first.isBlank() || last.isBlank()) throw new IllegalArgumentException("Введите номер, фамилию и имя"); if(id!=null && ((Number)student(id).get("group_id")).longValue()!=group) throw new IllegalArgumentException("Перевод в другую группу не поддерживается"); repository.saveStudent(id,book.trim(),last.trim(),first.trim(),middle==null?"":middle.trim(),group,active);}
    @Transactional public void saveDiscipline(Long id,String code,String name){if(name.isBlank()) throw new IllegalArgumentException("Введите название"); repository.saveDiscipline(id,code==null?"":code.trim(),name.trim());}
    public Map<String,Object> groupByCode(String code){return repository.groupByCode(code.trim());}
    public boolean studentBookExists(String book){return repository.studentBookExists(book.trim());}
    @Transactional public void insertImportedStudent(String book,String last,String first,String middle,long group){repository.insertStudent(book,last,first,middle,group);}
}
