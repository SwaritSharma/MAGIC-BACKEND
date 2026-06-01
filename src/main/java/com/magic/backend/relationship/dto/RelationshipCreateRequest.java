package com.magic.backend.relationship.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RelationshipCreateRequest {

    @NotBlank(message = "Relationship name is required")
    @Size(max = 255, message = "Relationship name must be less than 255 characters")
    private String name;

    @NotBlank(message = "Partner email is required")
    @Email(message = "Invalid email format")
    private String partnerEmail;
}
