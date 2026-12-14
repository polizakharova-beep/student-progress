package ru.university.studentprogress.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRepository {
    private final JdbcClient db;
    public JdbcRepository(JdbcClient db) { this.db = db; }
    public List<Map<String,Object>> groups() { return db.sql("select id,code,name,(select count(*) from students s where s.group_id=academic_groups.id) students_count from academic_groups order by code").query().listOfRows(); }
    public List<Map<String,Object>> disciplines() { return db.sql("select id,coalesce(code,'') code,name from disciplines order by name").query().listOfRows(); }
    public List<Map<String,Object>> students(String q, Long groupId) { return db.sql("select s.*,g.code group_code from students s join academic_groups g on g.id=s.group_id where (:q='' or lower(s.last_name||' '||s.first_name||' '||s.middle_name||' '||s.record_book_number) like lower('%' || :q || '%')) and (:groupId=0 or s.group_id=:groupId) order by s.last_name,s.first_name").param("q",q==null?"":q).param("groupId",groupId==null?0:groupId).query().listOfRows(); }
    public List<Map<String,Object>> allGroups() { return db.sql("select id,code,name from academic_groups order by code").query().listOfRows(); }
    public Map<String,Object> groupByCode(String code) { var rows=db.sql("select id,code,name from academic_groups where code=:code").param("code",code).query().listOfRows(); return rows.isEmpty()?null:rows.get(0); }
    public boolean studentBookExists(String book) { return db.sql("select count(*) from students where record_book_number=:book").param("book",book).query(Long.class).single() > 0; }
    public void insertStudent(String book,String last,String first,String middle,long group) { db.sql("insert into students(record_book_number,last_name,first_name,middle_name,group_id,active) values(:book,:last,:first,:middle,:group,1)").params(Map.of("book",book,"last",last,"first",first,"middle",middle,"group",group)).update(); }
    public Map<String,Object> group(long id) { return db.sql("select * from academic_groups where id=:id").param("id",id).query().singleRow(); }
    public Map<String,Object> student(long id) { return db.sql("select * from students where id=:id").param("id",id).query().singleRow(); }
    public Map<String,Object> discipline(long id) { return db.sql("select * from disciplines where id=:id").param("id",id).query().singleRow(); }
    public void saveGroup(Long id,String code,String name) { if(id==null) db.sql("insert into academic_groups(code,name) values(:code,:name)").param("code",code).param("name",name).update(); else db.sql("update academic_groups set code=:code,name=:name where id=:id").params(Map.of("id",id,"code",code,"name",name)).update(); }
    public void deleteGroup(long id) { db.sql("delete from academic_groups where id=:id").param("id",id).update(); }
    public void saveStudent(Long id,String book,String last,String first,String middle,long group,boolean active) { var p=Map.of("id",id==null?0:id,"book",book,"last",last,"first",first,"middle",middle,"group",group,"active",active?1:0); if(id==null) db.sql("insert into students(record_book_number,last_name,first_name,middle_name,group_id,active) values(:book,:last,:first,:middle,:group,:active)").params(p).update(); else db.sql("update students set record_book_number=:book,last_name=:last,first_name=:first,middle_name=:middle,group_id=:group,active=:active where id=:id").params(p).update(); }
    public void saveDiscipline(Long id,String code,String name) { var p=new java.util.HashMap<String,Object>(); p.put("id",id==null?0:id); p.put("code",code.isBlank()?null:code); p.put("name",name); if(id==null) db.sql("insert into disciplines(code,name) values(:code,:name)").params(p).update(); else db.sql("update disciplines set code=:code,name=:name where id=:id").params(p).update(); }
}
