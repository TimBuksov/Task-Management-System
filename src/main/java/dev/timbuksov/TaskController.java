package dev.timbuksov;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
  private final TaskRepository tasks;

  public TaskController(TaskRepository tasks) {
    this.tasks = tasks;
  }

  static final class TaskRequest {
    @NotBlank public String title;
    public String details;
    @NotNull public Task.Status status = Task.Status.TODO;
    @NotNull public Task.Priority priority = Task.Priority.MEDIUM;
    public LocalDate dueDate;

    void applyTo(Task task) {
      task.title = title;
      task.details = details;
      task.status = status;
      task.priority = priority;
      task.dueDate = dueDate;
    }
  }

  record StatusUpdate(@NotNull Task.Status status) {
    @JsonCreator
    static StatusUpdate fromJson(@JsonProperty("status") String status) {
      return new StatusUpdate(status == null ? null : Task.Status.valueOf(status));
    }
  }

  @GetMapping
  public List<Task> list(@RequestParam(required = false) Task.Status status) {
    return tasks.findAll().stream()
        .filter(task -> status == null || status == task.status)
        .sorted(Comparator.comparing(task -> task.id))
        .toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Task add(@Valid @RequestBody TaskRequest request) {
    Task task = new Task();
    request.applyTo(task);
    return tasks.save(task);
  }

  @PutMapping("/{id}")
  public Task edit(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
    Task task = findTask(id);
    request.applyTo(task);
    return tasks.save(task);
  }

  @PatchMapping("/{id}/status")
  public Task updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdate request) {
    Task task = findTask(id);
    task.status = request.status();
    return tasks.save(task);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    tasks.delete(findTask(id));
  }

  private Task findTask(Long id) {
    return tasks
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
  }
}
