package dev.timbuksov;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @NotBlank public String title;
  public String details;

  @NotNull
  @Enumerated(EnumType.STRING)
  public Status status = Status.TODO;

  @NotNull
  @Enumerated(EnumType.STRING)
  public Priority priority = Priority.MEDIUM;

  public LocalDate dueDate;

  public enum Status {
    TODO,
    IN_PROGRESS,
    DONE
  }

  public enum Priority {
    LOW,
    MEDIUM,
    HIGH
  }
}
