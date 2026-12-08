package com.snippet.gig.requestDto;

import com.snippet.gig.enums.Priority;
import com.snippet.gig.enums.Status;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateTaskRequest {
    @Size(max = 150, message = "title must be at most 150 characters")
    private String title;
    @Size(max = 255, message = "description must be at most 255 characters")
    private String description;
    private LocalDateTime dueDate;
    private Priority priority;
    private Status status;
}
