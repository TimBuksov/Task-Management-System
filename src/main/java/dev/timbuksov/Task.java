package dev.timbuksov;
import jakarta.persistence.*;import jakarta.validation.constraints.*;import java.time.LocalDate;
@Entity @Table(name="tasks") public class Task {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank public String title; public String details;
 @NotNull @Enumerated(EnumType.STRING) public Status status=Status.TODO;
 @NotNull @Enumerated(EnumType.STRING) public Priority priority=Priority.MEDIUM;
 public LocalDate dueDate;
 public enum Status{TODO,IN_PROGRESS,DONE} public enum Priority{LOW,MEDIUM,HIGH}
}
