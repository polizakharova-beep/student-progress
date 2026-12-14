package ru.university.studentprogress.controller;

import java.util.Map; import org.springframework.dao.DataAccessException; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.studentprogress.service.CatalogService;

@Controller
public class ApplicationController {
 private final CatalogService service; public ApplicationController(CatalogService service){this.service=service;}
 @GetMapping("/") public String home(Model m){m.addAttribute("groups",service.groups().size());m.addAttribute("students",service.students("",0L).size());m.addAttribute("disciplines",service.disciplines().size());return "home";}
 @GetMapping("/groups") public String groups(Model m){m.addAttribute("groups",service.groups());return "groups";}
 @GetMapping("/groups/new") public String newGroup(){return "group-form";}
 @GetMapping("/groups/{id}/edit") public String editGroup(@PathVariable long id,Model m){m.addAttribute("item",service.group(id));return "group-form";}
 @PostMapping("/groups/save") public String saveGroup(@RequestParam(required=false) Long id,@RequestParam String code,@RequestParam String name,RedirectAttributes ra){try{if(code.isBlank()||name.isBlank())throw new IllegalArgumentException();service.saveGroup(id,code,name);ra.addFlashAttribute("success","Группа сохранена");}catch(Exception e){ra.addFlashAttribute("error",message(e,"Не удалось сохранить группу"));}return "redirect:/groups";}
 @PostMapping("/groups/{id}/delete") public String deleteGroup(@PathVariable long id,RedirectAttributes ra){try{service.deleteGroup(id);ra.addFlashAttribute("success","Группа удалена");}catch(Exception e){ra.addFlashAttribute("error",message(e,"Группу нельзя удалить: сначала удалите связанные данные"));}return "redirect:/groups";}
 @GetMapping("/students") public String students(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") Long groupId,Model m){m.addAttribute("items",service.students(q,groupId));m.addAttribute("groups",service.allGroups());m.addAttribute("q",q);m.addAttribute("groupId",groupId);return "students";}
 @GetMapping("/students/new") public String newStudent(Model m){m.addAttribute("groups",service.allGroups());return "student-form";}
 @GetMapping("/students/{id}/edit") public String editStudent(@PathVariable long id,Model m){m.addAttribute("item",service.student(id));m.addAttribute("groups",service.allGroups());return "student-form";}
 @PostMapping("/students/save") public String saveStudent(@RequestParam(required=false) Long id,@RequestParam String book,@RequestParam String last,@RequestParam String first,@RequestParam(defaultValue="") String middle,@RequestParam long group,@RequestParam(defaultValue="false") boolean active,RedirectAttributes ra){try{service.saveStudent(id,book,last,first,middle,group,active);ra.addFlashAttribute("success","Студент сохранён");}catch(Exception e){ra.addFlashAttribute("error",message(e,"Не удалось сохранить студента"));}return "redirect:/students";}
 @PostMapping("/students/{id}/deactivate") public String deactivate(@PathVariable long id,RedirectAttributes ra){var s=service.student(id);service.saveStudent(id,(String)s.get("record_book_number"),(String)s.get("last_name"),(String)s.get("first_name"),(String)s.get("middle_name"),((Number)s.get("group_id")).longValue(),false);ra.addFlashAttribute("success","Студент деактивирован");return "redirect:/students";}
 @GetMapping("/disciplines") public String disciplines(Model m){m.addAttribute("items",service.disciplines());return "disciplines";}
 @GetMapping("/disciplines/new") public String newDiscipline(){return "discipline-form";}
 @GetMapping("/disciplines/{id}/edit") public String editDiscipline(@PathVariable long id,Model m){m.addAttribute("item",service.discipline(id));return "discipline-form";}
 @PostMapping("/disciplines/save") public String saveDiscipline(@RequestParam(required=false) Long id,@RequestParam(defaultValue="") String code,@RequestParam String name,RedirectAttributes ra){try{service.saveDiscipline(id,code,name);ra.addFlashAttribute("success","Дисциплина сохранена");}catch(Exception e){ra.addFlashAttribute("error",message(e,"Не удалось сохранить дисциплину"));}return "redirect:/disciplines";}
 private String message(Exception e,String fallback){if(e instanceof DataAccessException && e.getMessage()!=null && e.getMessage().toLowerCase().contains("unique"))return "Такое значение уже существует";return fallback;}
}
