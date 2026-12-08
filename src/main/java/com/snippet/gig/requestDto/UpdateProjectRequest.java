package com.snippet.gig.requestDto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@ToString
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateProjectRequest {
    @Size(max = 2000, message = "description must be at most 2000 characters")
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
}
