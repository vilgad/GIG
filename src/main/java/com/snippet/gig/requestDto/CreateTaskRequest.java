package com.snippet.gig.requestDto;

import com.snippet.gig.enums.Priority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreateTaskRequest {
    @NotBlank(message = "title cannot be empty")
    @Size(max = 150, message = "title must be at most 150 characters")
    private String title;

    @Size(max = 255, message = "description must be at most 255 characters")
    private String description;

    @NotNull(message = "dueDate cannot be null")
    @Future(message = "dueDate must be in the future")
    private LocalDateTime dueDate;

    private Priority priority;
}
