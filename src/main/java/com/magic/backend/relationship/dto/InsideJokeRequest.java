package com.magic.backend.relationship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsideJokeRequest {

    @NotBlank(message = "Punchline is required")
    @Size(max = 255, message = "Punchline must be less than 255 characters")
    private String punchline;

    private String context;
}
