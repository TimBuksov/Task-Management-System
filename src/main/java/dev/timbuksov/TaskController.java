package dev.timbuksov;
import java.util.*;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/tasks") public class TaskController {
 private final TaskRepository repo;public TaskController(TaskRepository repo){this.repo=repo;}
 @GetMapping public List<Task> all(@RequestParam(required=false) Task.Status status){return repo.findAll().stream().filter(t->status==null||status==t.status).sorted(Comparator.comparing(t->t.id)).toList();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Task add(@Valid @RequestBody Task task){task.id=null;return repo.save(task);}
 @PutMapping("/{id}") public Task edit(@PathVariable Long id,@Valid @RequestBody Task incoming){Task task=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));task.title=incoming.title;task.details=incoming.details;task.status=incoming.status;task.priority=incoming.priority;task.dueDate=incoming.dueDate;return repo.save(task);}
 @PatchMapping("/{id}/status") public Task status(@PathVariable Long id,@RequestBody Map<String,String> body){Task task=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));try{task.status=Task.Status.valueOf(body.get("status"));}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");}return repo.save(task);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){if(!repo.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found");repo.deleteById(id);}
}
